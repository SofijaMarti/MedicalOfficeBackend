package rs.ac.bg.etf.medicalofficebackend.models;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "medicalofficeholiday")
public class Medicalofficeholiday {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "medicalOfficeId", nullable = false)
    private Medicaloffice medicalOffice;

    @Column(name = "holidayDate", nullable = false)
    private LocalDate holidayDate;

    @Column(name = "reason")
    private String reason;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Medicaloffice getMedicalOffice() {
        return medicalOffice;
    }

    public void setMedicalOffice(Medicaloffice medicalOffice) {
        this.medicalOffice = medicalOffice;
    }

    public LocalDate getHolidayDate() {
        return holidayDate;
    }

    public void setHolidayDate(LocalDate holidayDate) {
        this.holidayDate = holidayDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

}