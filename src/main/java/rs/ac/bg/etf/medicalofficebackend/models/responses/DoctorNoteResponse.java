package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;
import java.time.LocalDate;

public record DoctorNoteResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        LocalDate appointmentDate,
        String notes,
        Instant createdAt
) {
}
