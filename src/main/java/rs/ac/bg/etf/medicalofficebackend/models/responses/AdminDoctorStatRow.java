package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminDoctorStatRow(
        String firstName,
        String lastName,
        String specializationName,
        long appointmentCount,
        double averageRating
) {
}
