package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;

public record AdminOfficeStatsResponse(
        long totalOffices,
        long appointmentsThisMonth,
        List<AdminOfficeStatRow> rows
) {
}
