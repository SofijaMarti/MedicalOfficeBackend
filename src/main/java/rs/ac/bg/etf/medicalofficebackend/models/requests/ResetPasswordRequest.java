package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {

    @NotBlank(message = "Reset token is required!")
    private String token;

    @NotBlank(message = "New password is required!")
    @Size(min = 6, max = 255, message = "New password must have at least 6 characters!")
    @Pattern(regexp = ".*[A-Z].*", message = "New password must contain at least one uppercase letter!")
    @Pattern(regexp = ".*[0-9].*", message = "New password must contain at least one number!")
    private String newPassword;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
