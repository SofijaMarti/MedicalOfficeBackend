package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;
import java.time.LocalDate;

public record DoctorReportResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        LocalDate appointmentDate,
        Instant createdAt
) {
}
