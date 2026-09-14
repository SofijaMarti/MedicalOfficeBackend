package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record AboutStatsResponse(
        long clinicsCount,
        long doctorsCount,
        long patientsCount,
        BigDecimal averageRating
) {
}
