package rs.ac.bg.etf.medicalofficebackend.models.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SpecializationRequest {

    @NotBlank(message = "Specialization name is required!")
    @Size(max = 100, message = "Specialization name can have at most 100 characters!")
    private String name;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
