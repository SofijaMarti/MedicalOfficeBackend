package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record DoctorLeaveRequestResponse(
        Integer id,
        LocalDate dateFrom,
        LocalDate dateTo,
        String reason,
        String status
) {
}
