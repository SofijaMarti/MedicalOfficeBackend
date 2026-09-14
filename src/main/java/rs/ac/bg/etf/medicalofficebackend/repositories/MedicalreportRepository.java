package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalreport;

import java.util.List;

public interface MedicalreportRepository extends JpaRepository<Medicalreport, Integer> {
    List<Medicalreport> findByAppointment_Patient_IdOrderByCreatedAtDesc(Integer patientId);

    List<Medicalreport> findByAppointment_Doctor_IdOrderByCreatedAtDesc(Integer doctorId);

    Medicalreport findByAppointmentId(Integer appointmentId);
}
