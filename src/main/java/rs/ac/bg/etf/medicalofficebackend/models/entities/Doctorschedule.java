package rs.ac.bg.etf.medicalofficebackend.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalTime;

@Entity
@Table(name = "doctorschedule")
public class Doctorschedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "doctorOfficeId", nullable = false)
    private Doctoroffice doctorOffice;

    @NotNull
    @Lob
    @Column(name = "dayOfWeek", nullable = false)
    private String dayOfWeek;

    @NotNull
    @Column(name = "timeFrom", nullable = false)
    private LocalTime timeFrom;

    @NotNull
    @Column(name = "timeTo", nullable = false)
    private LocalTime timeTo;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Doctoroffice getDoctorOffice() {
        return doctorOffice;
    }

    public void setDoctorOffice(Doctoroffice doctorOffice) {
        this.doctorOffice = doctorOffice;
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