package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Patientallergy;

import java.util.List;

public interface PatientallergyRepository extends JpaRepository<Patientallergy, Integer> {
    List<Patientallergy> findByPatientId(Integer patientId);

    List<Patientallergy> findByPatientIdIn(List<Integer> patientIds);
}
