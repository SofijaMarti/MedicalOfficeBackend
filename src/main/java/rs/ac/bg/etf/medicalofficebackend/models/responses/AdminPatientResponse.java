package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;
import java.time.LocalDate;

public record AdminPatientResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Instant registeredAt
) {
}
