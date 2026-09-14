package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicaloffice;

public interface MedicalofficeRepository extends JpaRepository<Medicaloffice, Integer> {
}
