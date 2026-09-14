package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class RequestLeaveRequest {

    @NotNull(message = "Start date is required!")
    private LocalDate dateFrom;

    @NotNull(message = "End date is required!")
    private LocalDate dateTo;

    @Size(max = 500, message = "Reason can have at most 500 characters!")
    private String reason;

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
