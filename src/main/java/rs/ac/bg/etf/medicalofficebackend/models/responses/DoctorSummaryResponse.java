package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record DoctorSummaryResponse(
        Integer id,
        String firstName,
        String lastName,
        Integer specializationId,
        String specializationName,
        BigDecimal averageRating,
        long reviewCount,
        String officeName,
        String officeAddress,
        String officeCity
) {
}
