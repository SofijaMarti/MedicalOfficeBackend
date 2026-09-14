package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminOccupancyResponse(
        Integer officeId,
        String officeName,
        int percentage
) {
}
