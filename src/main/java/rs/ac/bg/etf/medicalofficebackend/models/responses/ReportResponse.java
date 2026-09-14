package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;
import java.time.LocalDate;

public record ReportResponse(
        Integer id,
        String doctorFirstName,
        String doctorLastName,
        LocalDate appointmentDate,
        String notes,
        Instant createdAt
) {
}
