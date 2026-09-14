package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AddPatientRequest {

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

    @NotBlank(message = "JMBG is required!")
    @Size(max = 13, message = "JMBG can have at most 13 characters!")
    private String jmbg;

    private String allergies;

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

    public String getJmbg() {
        return jmbg;
    }

    public void setJmbg(String jmbg) {
        this.jmbg = jmbg;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }
}
