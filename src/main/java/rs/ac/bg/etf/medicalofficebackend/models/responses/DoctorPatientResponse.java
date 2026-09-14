package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DoctorPatientResponse(
        Integer id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String phone,
        String email,
        LocalDate lastVisitDate
) {
}
