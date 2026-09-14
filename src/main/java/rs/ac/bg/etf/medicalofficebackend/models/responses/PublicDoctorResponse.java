package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record PublicDoctorResponse(
        Integer id,
        String firstName,
        String lastName,
        Integer specializationId,
        String specializationName,
        String biography,
        BigDecimal averageRating,
        long reviewCount,
        String officeName,
        String officeAddress,
        String officeCity
) {
}
