package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DoctorRecentPatientResponse(
        Integer patientId,
        String firstName,
        String lastName,
        LocalDate lastVisitDate
) {
}
