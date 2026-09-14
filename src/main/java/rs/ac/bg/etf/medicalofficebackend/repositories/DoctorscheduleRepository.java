package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctorschedule;

import java.util.List;

public interface DoctorscheduleRepository extends JpaRepository<Doctorschedule, Integer> {
    List<Doctorschedule> findByDoctorOfficeId(Integer doctorOfficeId);
}
