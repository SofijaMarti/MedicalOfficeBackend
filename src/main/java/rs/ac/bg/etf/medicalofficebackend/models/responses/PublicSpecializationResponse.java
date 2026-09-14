package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record PublicSpecializationResponse(
        Integer id,
        String name,
        String description,
        long doctorCount
) {
}
