package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required!")
    private String currentPassword;

    @NotBlank(message = "New password is required!")
    @Size(min = 6, max = 255, message = "New password must have at least 6 characters!")
    @Pattern(regexp = ".*[A-Z].*", message = "New password must contain at least one uppercase letter!")
    @Pattern(regexp = ".*[0-9].*", message = "New password must contain at least one number!")
    private String newPassword;

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
