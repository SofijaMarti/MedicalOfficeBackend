package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DoctorTherapyResponse(
        Integer id,
        Integer patientId,
        String patientFirstName,
        String patientLastName,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {
}
