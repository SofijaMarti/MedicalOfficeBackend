package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;

public record AdminOfficeLocationResponse(
        Integer id,
        String name,
        String address,
        String city,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
