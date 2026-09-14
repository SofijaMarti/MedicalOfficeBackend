package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
        Integer id,
        String doctorFirstName,
        String doctorLastName,
        String specializationName,
        LocalDate appointmentDate,
        LocalTime startTime,
        LocalTime endTime,
        String reason,
        String status
) {
}
