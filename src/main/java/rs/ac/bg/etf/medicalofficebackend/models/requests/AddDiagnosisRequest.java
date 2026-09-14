package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddDiagnosisRequest {

    @NotNull(message = "Appointment is required!")
    private Integer appointmentId;

    @NotBlank(message = "Diagnosis name is required!")
    @Size(max = 255, message = "Diagnosis name can have at most 255 characters!")
    private String name;

    private String description;

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
