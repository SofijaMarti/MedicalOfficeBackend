package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DoctorVitalSignResponse(
        Integer id,
        Integer patientId,
        String patientFirstName,
        String patientLastName,
        LocalDate date,
        String bloodPressure,
        Integer pulse,
        BigDecimal temperature,
        BigDecimal weight
) {
}
