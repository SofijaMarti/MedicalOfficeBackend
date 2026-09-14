package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;
import java.util.Map;

public record AdminAppointmentStatsResponse(
        long totalThisMonth,
        Map<String, Long> statusCounts,
        List<AdminAppointmentResponse> recent
) {
}
