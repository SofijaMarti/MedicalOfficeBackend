package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminSpecializationStatResponse(
        String name,
        long appointmentCount,
        int percentage
) {
}
