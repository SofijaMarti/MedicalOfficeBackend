package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AddVitalSignRequest {

    @NotNull(message = "Appointment is required!")
    private Integer appointmentId;

    private String bloodPressure;

    private Integer pulse;

    private BigDecimal temperature;

    private BigDecimal weight;

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public Integer getPulse() {
        return pulse;
    }

    public void setPulse(Integer pulse) {
        this.pulse = pulse;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }
}
