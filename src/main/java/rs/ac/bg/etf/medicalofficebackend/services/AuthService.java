package rs.ac.bg.etf.medicalofficebackend.services;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.etf.medicalofficebackend.configuration.JwtProperties;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidResetTokenException;
import rs.ac.bg.etf.medicalofficebackend.models.entities.PasswordResetToken;
import rs.ac.bg.etf.medicalofficebackend.models.entities.PatientProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ForgotPasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.LoginRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.RegisterRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ResetPasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.responses.LoginResponse;
import rs.ac.bg.etf.medicalofficebackend.repositories.PasswordResetTokenRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private static final Duration RESET_TOKEN_VALIDITY = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;
    private final TokenService tokenService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final MailService mailService;
    private final String frontendUrl;

    public AuthService(UserRepository userRepository, PatientProfileRepository patientProfileRepository, PasswordEncoder passwordEncoder,
                        JwtProperties jwtProperties, TokenService tokenService, PasswordResetTokenRepository passwordResetTokenRepository,
                        MailService mailService, @Value("${frontend.url}") String frontendUrl) {
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProperties = jwtProperties;
        this.tokenService = tokenService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.mailService = mailService;
        this.frontendUrl = frontendUrl;
    }

    private static final String ACCESS_TOKEN_COOKIE = "accessToken";
    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";

    public LoginResponse login(LoginRequest loginRequest, HttpServletResponse response) throws InvalidCredentialsException {
        User user = userRepository.findByEmail(loginRequest.getEmail());
        if (user == null) {
            logger.warn("Login failed: no user found for email '{}'", loginRequest.getEmail());
            throw new InvalidCredentialsException("Invalid credentials");
        }
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            logger.warn("Login failed: password mismatch for email '{}'", loginRequest.getEmail());
            throw new InvalidCredentialsException("Invalid credentials");
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            logger.warn("Login failed: account deactivated for email '{}'", loginRequest.getEmail());
            throw new InvalidCredentialsException("This account has been deactivated");
        }
        logger.info("Login succeeded for email '{}'", loginRequest.getEmail());
        return generateResponse(user, response, loginRequest.isRememberMe());
    }

    @Transactional
    public LoginResponse register(RegisterRequest registerRequest, HttpServletResponse response) throws EmailAlreadyInUseException, DuplicateFieldException {
        if (userRepository.findByEmail(registerRequest.getEmail()) != null) {
            logger.warn("Registration failed: email '{}' already in use", registerRequest.getEmail());
            throw new EmailAlreadyInUseException("An account with this email already exists");
        }
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            logger.warn("Registration failed: username '{}' already in use", registerRequest.getUsername());
            throw new DuplicateFieldException("This username is already taken");
        }
        if (patientProfileRepository.existsByJmbg(registerRequest.getJmbg())) {
            logger.warn("Registration failed: JMBG already in use");
            throw new DuplicateFieldException("An account with this JMBG already exists");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setRole("PATIENT");
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        PatientProfile patientProfile = new PatientProfile();
        patientProfile.setUsers(user);
        patientProfile.setDateOfBirth(registerRequest.getDateOfBirth());
        patientProfile.setGender(registerRequest.getGender());
        patientProfile.setAddress(registerRequest.getAddress());
        patientProfile.setCity(registerRequest.getCity());
        patientProfile.setJmbg(registerRequest.getJmbg());
        patientProfileRepository.save(patientProfile);

        logger.info("Registration succeeded for email '{}'", user.getEmail());
        return generateResponse(user, response, true);
    }

    public void logout(HttpServletResponse response) {
        clearAuthCookie(response, ACCESS_TOKEN_COOKIE);
        clearAuthCookie(response, REFRESH_TOKEN_COOKIE);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            logger.info("Password reset requested for unknown email '{}'", request.getEmail());
            return;
        }

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(UUID.randomUUID().toString());
        resetToken.setExpiresAt(Instant.now().plus(RESET_TOKEN_VALIDITY));
        resetToken.setUsed(false);
        resetToken.setCreatedAt(Instant.now());
        passwordResetTokenRepository.save(resetToken);

        String resetLink = frontendUrl + "/resetPassword?token=" + resetToken.getToken();
        mailService.sendPasswordResetEmail(user.getEmail(), resetLink);
        logger.info("Password reset email sent for '{}'", user.getEmail());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) throws InvalidResetTokenException {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken());
        if (resetToken == null) {
            throw new InvalidResetTokenException("This reset link is invalid.");
        }
        if (Boolean.TRUE.equals(resetToken.getUsed())) {
            throw new InvalidResetTokenException("This reset link has already been used.");
        }
        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidResetTokenException("This reset link has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        logger.info("Password reset succeeded for email '{}'", user.getEmail());
    }

    private LoginResponse generateResponse(User user, HttpServletResponse response, boolean rememberMe) {
        UserDetails userDetails = mapToUserDetails(user);
        long now = System.currentTimeMillis();
        Map<String, Object> claims = Map.of(
                "role", user.getRole(),
                "userId", user.getId()
        );
        String accessToken = tokenService.generateToken(userDetails, new Date(now + jwtProperties.accessTokenExpiration()), claims);
        String refreshToken = tokenService.generateToken(userDetails, new Date(now + jwtProperties.refreshTokenExpiration()), claims);

        Long accessMaxAge = rememberMe ? jwtProperties.accessTokenExpiration() / 1000 : null;
        Long refreshMaxAge = rememberMe ? jwtProperties.refreshTokenExpiration() / 1000 : null;

        setAuthCookie(response, ACCESS_TOKEN_COOKIE, accessToken, accessMaxAge);
        setAuthCookie(response, REFRESH_TOKEN_COOKIE, refreshToken, refreshMaxAge);

        return new LoginResponse(
                user.getId(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }

    private void setAuthCookie(HttpServletResponse response, String name, String value, Long maxAgeSeconds) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/");
        if (maxAgeSeconds != null) {
            builder.maxAge(maxAgeSeconds);
        }
        response.addHeader(HttpHeaders.SET_COOKIE, builder.build().toString());
    }

    private void clearAuthCookie(HttpServletResponse response, String name) {
        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private UserDetails mapToUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())))
                .build();
    }
}
