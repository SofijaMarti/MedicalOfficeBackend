package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record ReviewsSummaryResponse(
        BigDecimal averageRating,
        long totalCount
) {
}
