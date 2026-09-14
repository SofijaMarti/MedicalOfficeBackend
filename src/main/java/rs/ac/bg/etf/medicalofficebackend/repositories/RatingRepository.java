package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Rating;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
    long countByDoctorId(Integer doctorId);

    List<Rating> findByPatientId(Integer patientId);

    List<Rating> findAllByOrderByCreatedAtDesc();

    List<Rating> findByDoctorIdOrderByCreatedAtDesc(Integer doctorId);

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.doctor.id = :doctorId")
    Double averageRatingByDoctorId(@Param("doctorId") Integer doctorId);

    @Query("SELECT AVG(r.rating) FROM Rating r")
    Double averageRatingOverall();
}
