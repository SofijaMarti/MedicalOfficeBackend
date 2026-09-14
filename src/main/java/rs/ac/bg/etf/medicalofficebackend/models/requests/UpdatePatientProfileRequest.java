package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class UpdatePatientProfileRequest {

    @NotBlank(message = "First name is required!")
    @Size(max = 50, message = "First name can have at most 50 characters!")
    private String firstName;

    @NotBlank(message = "Last name is required!")
    @Size(max = 50, message = "Last name can have at most 50 characters!")
    private String lastName;

    @NotBlank(message = "Phone is required!")
    @Size(max = 30, message = "Phone can have at most 30 characters!")
    private String phone;

    @NotBlank(message = "Address is required!")
    @Size(max = 255, message = "Address can have at most 255 characters!")
    private String address;

    @NotBlank(message = "City is required!")
    @Size(max = 100, message = "City can have at most 100 characters!")
    private String city;

    @NotNull(message = "Date of birth is required!")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required!")
    private String gender;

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}
