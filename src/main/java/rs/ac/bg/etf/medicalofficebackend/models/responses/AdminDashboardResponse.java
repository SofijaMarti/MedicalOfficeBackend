package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;

public record AdminDashboardResponse(
        AdminStatsResponse stats,
        List<ChartPointResponse> appointmentsChart,
        List<AdminTopDoctorResponse> topDoctors,
        List<AdminSpecializationStatResponse> specializations,
        List<AdminRecentAppointmentResponse> recentAppointments
) {
}
