package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record TherapyResponse(
        Integer id,
        String name,
        String dosage,
        String frequency,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {
}
