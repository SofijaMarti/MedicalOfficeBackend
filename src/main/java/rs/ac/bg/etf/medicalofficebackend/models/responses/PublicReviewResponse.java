package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;

public record PublicReviewResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        String doctorFirstName,
        String doctorLastName,
        String officeName,
        Integer rating,
        String comment,
        Instant createdAt
) {
}
