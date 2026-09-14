package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Vitalsign;

import java.util.List;

public interface VitalsignRepository extends JpaRepository<Vitalsign, Integer> {
    List<Vitalsign> findByAppointment_Doctor_Id(Integer doctorId);
}
