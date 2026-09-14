package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;

public record DoctorReviewResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        Integer rating,
        String comment,
        Instant createdAt
) {
}
