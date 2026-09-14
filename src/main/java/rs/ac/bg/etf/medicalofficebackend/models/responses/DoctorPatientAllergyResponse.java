package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record DoctorPatientAllergyResponse(
        Integer patientId,
        String patientFirstName,
        String patientLastName,
        String allergyName,
        String description
) {
}
