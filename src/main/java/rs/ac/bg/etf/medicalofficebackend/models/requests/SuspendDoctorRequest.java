package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class SuspendDoctorRequest {

    @NotNull(message = "Start date is required!")
    private LocalDate startDate;

    @NotNull(message = "End date is required!")
    private LocalDate endDate;

    @NotNull(message = "Reason is required!")
    @Size(max = 500, message = "Reason can have at most 500 characters!")
    private String reason;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
