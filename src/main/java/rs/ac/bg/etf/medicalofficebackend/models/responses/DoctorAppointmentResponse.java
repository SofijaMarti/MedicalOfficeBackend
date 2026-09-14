package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;
import java.time.LocalTime;

public record DoctorAppointmentResponse(
        Integer id,
        Integer patientId,
        String patientFirstName,
        String patientLastName,
        LocalDate appointmentDate,
        LocalTime startTime,
        LocalTime endTime,
        String reason,
        String status
) {
}
