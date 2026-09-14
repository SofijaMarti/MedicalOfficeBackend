package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;

public record NotificationResponse(
        Integer id,
        String title,
        String message,
        String type,
        boolean isRead,
        Instant createdAt
) {
}
