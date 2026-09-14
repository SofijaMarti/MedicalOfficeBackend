package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalofficeworkinghour;

import java.util.List;

public interface MedicalofficeworkinghourRepository extends JpaRepository<Medicalofficeworkinghour, Integer> {
    List<Medicalofficeworkinghour> findByMedicalOfficeId(Integer medicalOfficeId);
}
