package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Therapy;

import java.util.List;

public interface TherapyRepository extends JpaRepository<Therapy, Integer> {
    List<Therapy> findByDiagnosis_Appointment_Patient_IdAndStatusOrderByStartDateDesc(Integer patientId, String status);

    List<Therapy> findByDiagnosis_Appointment_Patient_IdOrderByStartDateDesc(Integer patientId);

    List<Therapy> findByDiagnosis_Appointment_Doctor_IdAndStatusOrderByStartDateDesc(Integer doctorId, String status);

    List<Therapy> findByDiagnosis_Appointment_Doctor_IdOrderByStartDateDesc(Integer doctorId);
}
