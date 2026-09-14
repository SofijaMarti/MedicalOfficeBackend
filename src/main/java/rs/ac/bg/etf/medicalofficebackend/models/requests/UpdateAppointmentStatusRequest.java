package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateAppointmentStatusRequest {

    @Pattern(regexp = "PENDING|COMPLETED|CANCELLED", message = "Status must be PENDING, COMPLETED or CANCELLED!")
    private String status;

    @Size(max = 500, message = "Cancellation reason can have at most 500 characters!")
    private String cancellationReason;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
}
