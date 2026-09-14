package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record DoctorTherapyRecordResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        String name,
        String diagnosisName,
        String status
) {
}
