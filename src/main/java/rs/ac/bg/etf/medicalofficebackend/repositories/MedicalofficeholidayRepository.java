package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalofficeholiday;

import java.util.List;

public interface MedicalofficeholidayRepository extends JpaRepository<Medicalofficeholiday, Integer> {
    List<Medicalofficeholiday> findAllByOrderByHolidayDateAsc();
}
