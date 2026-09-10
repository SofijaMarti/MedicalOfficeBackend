package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.PatientProfile;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Integer> {
    boolean existsByJmbg(String jmbg);
}
