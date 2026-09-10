package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.DoctorProfile;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Integer> {
}
