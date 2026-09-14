package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddOfficeRequest {

    @NotBlank(message = "Office name is required!")
    @Size(max = 100, message = "Office name can have at most 100 characters!")
    private String name;

    @NotBlank(message = "Address is required!")
    @Size(max = 255, message = "Address can have at most 255 characters!")
    private String address;

    @NotBlank(message = "City is required!")
    @Size(max = 100, message = "City can have at most 100 characters!")
    private String city;

    @Size(max = 30, message = "Phone can have at most 30 characters!")
    private String phone;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
