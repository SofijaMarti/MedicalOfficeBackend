package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminTopDoctorResponse(
        Integer doctorId,
        String firstName,
        String lastName,
        String specializationName,
        double averageRating
) {
}
