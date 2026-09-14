package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;
import java.util.List;

public record DoctorRatingsOverviewResponse(
        BigDecimal averageRating,
        long reviewCount,
        double recommendPercentage,
        List<DoctorReviewResponse> reviews
) {
}
