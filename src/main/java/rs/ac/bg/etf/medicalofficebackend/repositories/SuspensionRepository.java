package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Suspension;

import java.time.Instant;
import java.util.List;

public interface SuspensionRepository extends JpaRepository<Suspension, Integer> {
    @Query("SELECT COUNT(s) FROM Suspension s WHERE :now BETWEEN s.startDate AND s.endDate")
    long countActive(@Param("now") Instant now);

    List<Suspension> findByStartDateBetween(Instant from, Instant to);

    List<Suspension> findAllByOrderByStartDateDesc();

    @Query("SELECT COUNT(s) FROM Suspension s WHERE s.doctor.id = :doctorId AND :now BETWEEN s.startDate AND s.endDate")
    long countActiveForDoctor(@Param("doctorId") Integer doctorId, @Param("now") Instant now);

    @Query("SELECT s FROM Suspension s WHERE s.doctor.id = :doctorId AND :now BETWEEN s.startDate AND s.endDate")
    List<Suspension> findActiveForDoctor(@Param("doctorId") Integer doctorId, @Param("now") Instant now);
}
