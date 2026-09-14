package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminStatsResponse(
        long patientsCount,
        int patientsGrowthPercent,
        long doctorsCount,
        long doctorsNewThisMonth,
        long officesCount,
        long officesNewThisMonth,
        long appointmentsCount,
        int appointmentsGrowthPercent,
        long suspendedDoctorsCount,
        long suspendedDoctorsNewThisMonth
) {
}
