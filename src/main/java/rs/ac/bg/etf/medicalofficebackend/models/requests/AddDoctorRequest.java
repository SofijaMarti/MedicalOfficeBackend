package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddDoctorRequest {

    @NotBlank(message = "Username is required!")
    @Size(max = 50, message = "Username can have at most 50 characters!")
    private String username;

    @NotBlank(message = "Password is required!")
    @Size(min = 6, max = 255, message = "Password must have at least 6 characters!")
    @Pattern(regexp = ".*[A-Z].*", message = "Password must contain at least one uppercase letter!")
    @Pattern(regexp = ".*[0-9].*", message = "Password must contain at least one number!")
    private String password;

    @NotBlank(message = "Email is required!")
    @Email(message = "Email is not valid address!")
    @Size(max = 100, message = "Email can have at most 100 characters!")
    private String email;

    @NotBlank(message = "Phone is required!")
    @Size(max = 30, message = "Phone can have at most 30 characters!")
    private String phone;

    @NotBlank(message = "First name is required!")
    @Size(max = 50, message = "First name can have at most 50 characters!")
    private String firstName;

    @NotBlank(message = "Last name is required!")
    @Size(max = 50, message = "Last name can have at most 50 characters!")
    private String lastName;

    @NotNull(message = "Specialization is required!")
    private Integer specializationId;

    @NotNull(message = "Medical office is required!")
    private Integer medicalOfficeId;

    private String biography;

    private String profileImageBase64;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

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

    public Integer getSpecializationId() {
        return specializationId;
    }

    public void setSpecializationId(Integer specializationId) {
        this.specializationId = specializationId;
    }

    public Integer getMedicalOfficeId() {
        return medicalOfficeId;
    }

    public void setMedicalOfficeId(Integer medicalOfficeId) {
        this.medicalOfficeId = medicalOfficeId;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public String getProfileImageBase64() {
        return profileImageBase64;
    }

    public void setProfileImageBase64(String profileImageBase64) {
        this.profileImageBase64 = profileImageBase64;
    }
}
