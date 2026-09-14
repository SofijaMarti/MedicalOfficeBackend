package rs.ac.bg.etf.medicalofficebackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class MedicalOfficeBackendApplication {

    static void main(String[] args) {
        SpringApplication.run(MedicalOfficeBackendApplication.class, args);
    }
}
