package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DiagnosisResponse(
        Integer id,
        String name,
        String description,
        LocalDate date,
        String doctorFirstName,
        String doctorLastName
) {
}
