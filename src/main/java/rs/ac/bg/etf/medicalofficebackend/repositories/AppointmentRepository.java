package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByPatientIdOrderByAppointmentDateDescStartTimeDesc(Integer patientId);

    List<Appointment> findByPatientIdAndAppointmentDateGreaterThanEqualOrderByAppointmentDateAscStartTimeAsc(
            Integer patientId, LocalDate date);

    boolean existsByDoctorIdAndAppointmentDateAndStartTimeAndStatusNot(
            Integer doctorId, LocalDate appointmentDate, LocalTime startTime, String status);

    List<Appointment> findByDoctorId(Integer doctorId);

    List<Appointment> findByDoctorIdAndAppointmentDateOrderByStartTimeAsc(Integer doctorId, LocalDate appointmentDate);

    List<Appointment> findByDoctorIdAndAppointmentDateBetween(Integer doctorId, LocalDate from, LocalDate to);

    List<Appointment> findByAppointmentDateBetween(LocalDate from, LocalDate to);
}
