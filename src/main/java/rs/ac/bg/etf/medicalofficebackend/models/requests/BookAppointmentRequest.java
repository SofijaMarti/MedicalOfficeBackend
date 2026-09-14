package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookAppointmentRequest {

    @NotNull(message = "Doctor is required!")
    private Integer doctorId;

    @NotNull(message = "Appointment date is required!")
    @FutureOrPresent(message = "Appointment date must be today or in the future!")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required!")
    private LocalTime startTime;

    @Size(max = 500, message = "Reason can have at most 500 characters!")
    private String reason;

    public Integer getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
