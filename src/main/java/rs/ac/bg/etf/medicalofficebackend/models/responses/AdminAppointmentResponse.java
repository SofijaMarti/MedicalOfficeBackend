package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;
import java.time.LocalTime;

public record AdminAppointmentResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        String doctorFirstName,
        String doctorLastName,
        String officeName,
        LocalDate appointmentDate,
        LocalTime startTime,
        String status
) {
}
