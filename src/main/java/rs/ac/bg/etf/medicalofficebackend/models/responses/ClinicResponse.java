package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record ClinicResponse(
        Integer id,
        String name,
        String address,
        String city,
        String phone,
        String description,
        String image,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
