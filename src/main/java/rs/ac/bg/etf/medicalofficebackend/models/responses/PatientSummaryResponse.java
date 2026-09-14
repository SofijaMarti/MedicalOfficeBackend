package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record PatientSummaryResponse(
        Integer id,
        String firstName,
        String lastName,
        String email
) {
}
