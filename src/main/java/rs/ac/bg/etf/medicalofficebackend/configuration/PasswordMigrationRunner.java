package rs.ac.bg.etf.medicalofficebackend.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;
import java.util.List;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PasswordMigrationRunner.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<User> users = userRepository.findAll();
        int migrated = 0;
        for (User user : users) {
            String currentPassword = user.getPassword();
            if (currentPassword != null && !currentPassword.startsWith("$2")) {
                user.setPassword(passwordEncoder.encode(currentPassword));
                userRepository.save(user);
                migrated++;
            }
        }
        logger.info("Password migration: hashed {} plain-text password(s) out of {} user(s).", migrated, users.size());
    }
}
