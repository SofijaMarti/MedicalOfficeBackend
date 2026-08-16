package rs.ac.bg.etf.medicalofficebackend.models;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalTime;

@Entity
@Table(name = "medicalofficeworkinghours")
public class Medicalofficeworkinghour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "medicalOfficeId", nullable = false)
    private Medicaloffice medicalOffice;

    @Lob
    @Column(name = "dayOfWeek", nullable = false)
    private String dayOfWeek;

    @Column(name = "timeFrom", nullable = false)
    private LocalTime timeFrom;

    @Column(name = "timeTo", nullable = false)
    private LocalTime timeTo;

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

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getTimeFrom() {
        return timeFrom;
    }

    public void setTimeFrom(LocalTime timeFrom) {
        this.timeFrom = timeFrom;
    }

    public LocalTime getTimeTo() {
        return timeTo;
    }

    public void setTimeTo(LocalTime timeTo) {
        this.timeTo = timeTo;
    }

}