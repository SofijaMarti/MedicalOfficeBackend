package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.util.List;

public record AdminPatientStatsResponse(
        long totalPatients,
        long newThisMonth,
        List<AgeGroupStat> ageGroups
) {
}
