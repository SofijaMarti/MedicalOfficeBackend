package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;
import java.time.LocalTime;

public record AdminRecentAppointmentResponse(
        Integer id,
        String patientFirstName,
        String patientLastName,
        String doctorFirstName,
        String doctorLastName,
        String specializationName,
        LocalDate appointmentDate,
        LocalTime startTime,
        String status
) {
}
