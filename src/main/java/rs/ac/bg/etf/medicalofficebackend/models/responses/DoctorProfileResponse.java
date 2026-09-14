package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record DoctorProfileResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String specializationName,
        String biography
) {
}
