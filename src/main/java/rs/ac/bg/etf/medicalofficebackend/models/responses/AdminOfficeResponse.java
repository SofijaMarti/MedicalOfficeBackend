package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminOfficeResponse(
        Integer id,
        String name,
        String address,
        String city,
        String phone,
        long doctorCount
) {
}
