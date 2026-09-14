package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record VisitHistoryResponse(
        LocalDate date,
        String diagnosisNames,
        String notes
) {
}
