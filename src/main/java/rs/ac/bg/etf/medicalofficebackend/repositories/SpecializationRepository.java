package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Specialization;

public interface SpecializationRepository extends JpaRepository<Specialization, Integer> {
    Specialization findByName(String name);
}
