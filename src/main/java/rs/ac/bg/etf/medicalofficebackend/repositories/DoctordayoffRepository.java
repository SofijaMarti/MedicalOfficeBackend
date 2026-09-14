package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctordayoff;

import java.util.List;

public interface DoctordayoffRepository extends JpaRepository<Doctordayoff, Integer> {
    long countByDoctorIdAndStatus(Integer doctorId, String status);

    List<Doctordayoff> findByDoctorIdOrderByDateFromDesc(Integer doctorId);

    List<Doctordayoff> findByDoctorIdAndStatusOrderByDateFromDesc(Integer doctorId, String status);

    List<Doctordayoff> findByStatusOrderByDateFromDesc(String status);
}
