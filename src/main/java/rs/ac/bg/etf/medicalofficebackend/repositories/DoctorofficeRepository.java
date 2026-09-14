package rs.ac.bg.etf.medicalofficebackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctoroffice;

public interface DoctorofficeRepository extends JpaRepository<Doctoroffice, Integer> {
    Doctoroffice findFirstByDoctorId(Integer doctorId);

    long countByMedicalOfficeId(Integer medicalOfficeId);
}
