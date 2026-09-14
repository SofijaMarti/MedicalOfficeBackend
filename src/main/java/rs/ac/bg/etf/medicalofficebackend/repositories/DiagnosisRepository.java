package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Diagnosis;

import java.util.List;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, Integer> {
    List<Diagnosis> findByAppointment_Patient_IdOrderByCreatedAtDesc(Integer patientId);

    List<Diagnosis> findByAppointment_Doctor_Id(Integer doctorId);

    List<Diagnosis> findByAppointmentId(Integer appointmentId);
}
