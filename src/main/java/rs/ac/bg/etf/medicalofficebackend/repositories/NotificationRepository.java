package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByPatientIdOrderByCreatedAtDesc(Integer patientId);

    long countByPatientIdAndIsReadFalse(Integer patientId);

    List<Notification> findByDoctorIdOrderByCreatedAtDesc(Integer doctorId);

    long countByDoctorIdAndIsReadFalse(Integer doctorId);

    List<Notification> findByAdminIdOrderByCreatedAtDesc(Integer adminId);

    long countByAdminIdAndIsReadFalse(Integer adminId);
}
