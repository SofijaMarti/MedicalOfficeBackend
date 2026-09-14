package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DoctorDiagnosisResponse(
        Integer id,
        Integer patientId,
        String patientFirstName,
        String patientLastName,
        String name,
        String description,
        LocalDate date
) {
}
