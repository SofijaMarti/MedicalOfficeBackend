package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;

public record DashboardResponse(
        long upcomingAppointmentsCount,
        long activeTherapiesCount,
        long diagnosesCount,
        long reportsCount,
        Double averageRatingGiven,
        long ratingsGivenCount,
        long unreadNotificationsCount,
        List<AppointmentResponse> upcomingAppointments,
        List<DiagnosisResponse> recentDiagnoses,
        List<TherapyResponse> activeTherapies,
        List<ReportResponse> recentReports,
        List<NotificationResponse> recentNotifications,
        List<HealthOverviewPoint> healthOverview
) {
}
