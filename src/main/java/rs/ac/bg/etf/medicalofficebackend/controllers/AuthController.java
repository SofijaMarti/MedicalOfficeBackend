package rs.ac.bg.etf.medicalofficebackend.controllers;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidResetTokenException;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ForgotPasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.LoginRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.RegisterRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ResetPasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.responses.LoginResponse;
import rs.ac.bg.etf.medicalofficebackend.services.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) throws InvalidCredentialsException {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(authService.login(loginRequest, response));
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest registerRequest, HttpServletResponse response) throws EmailAlreadyInUseException, DuplicateFieldException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(registerRequest, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        authService.logout(response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) throws InvalidResetTokenException {
        authService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

}
