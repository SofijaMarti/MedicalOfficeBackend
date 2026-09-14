package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminDoctorResponse(
        Integer id,
        String firstName,
        String lastName,
        String specializationName,
        String email,
        String phone,
        String officeName,
        String status
) {
}
