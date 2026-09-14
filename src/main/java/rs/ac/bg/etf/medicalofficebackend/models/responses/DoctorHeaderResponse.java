package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record DoctorHeaderResponse(
        String firstName,
        String lastName,
        String specializationName,
        long unreadNotificationsCount
) {
}
