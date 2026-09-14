package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record PatientProfileResponse(
        Integer id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        String address,
        String city,
        LocalDate dateOfBirth,
        String gender,
        String jmbg
) {
}
