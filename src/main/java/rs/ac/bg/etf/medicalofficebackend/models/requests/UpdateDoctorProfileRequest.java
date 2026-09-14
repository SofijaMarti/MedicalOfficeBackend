package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateDoctorProfileRequest {

    @NotBlank(message = "First name is required!")
    @Size(max = 50, message = "First name can have at most 50 characters!")
    private String firstName;

    @NotBlank(message = "Last name is required!")
    @Size(max = 50, message = "Last name can have at most 50 characters!")
    private String lastName;

    @NotBlank(message = "Phone is required!")
    @Size(max = 30, message = "Phone can have at most 30 characters!")
    private String phone;

    private String biography;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }
}
