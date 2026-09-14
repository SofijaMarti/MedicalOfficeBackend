package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record HealthOverviewPoint(
        String month,
        long completedTherapiesCount,
        long newDiagnosesCount
) {
}
