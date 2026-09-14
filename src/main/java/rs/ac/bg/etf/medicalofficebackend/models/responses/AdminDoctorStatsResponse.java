package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;

public record AdminDoctorStatsResponse(
        long totalDoctors,
        double averageRating,
        double avgAppointmentsPerDay,
        List<AdminDoctorStatRow> topDoctors
) {
}
