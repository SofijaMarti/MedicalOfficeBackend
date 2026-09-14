package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminSpecializationResponse(
        Integer id,
        String name,
        String description,
        long doctorCount
) {
}
