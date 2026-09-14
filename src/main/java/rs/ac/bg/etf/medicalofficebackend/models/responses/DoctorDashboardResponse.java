package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;
import java.util.List;

public record DoctorDashboardResponse(
        String firstName,
        String lastName,
        String specializationName,
        long todayAppointmentsCount,
        long completedThisWeekCount,
        long totalPatientsCount,
        BigDecimal averageRating,
        long reviewCount,
        long pendingLeaveRequestsCount,
        List<DoctorAppointmentResponse> todayAppointments,
        List<DiagnosisBreakdownItem> diagnosisBreakdown,
        List<DoctorRecentPatientResponse> recentPatients,
        List<DoctorReviewResponse> recentReviews
) {
}
