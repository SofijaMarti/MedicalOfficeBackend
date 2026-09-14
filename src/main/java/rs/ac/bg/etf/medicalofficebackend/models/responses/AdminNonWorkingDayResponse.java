package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record AdminNonWorkingDayResponse(
        Integer id,
        String doctorFirstName,
        String doctorLastName,
        LocalDate dateFrom,
        LocalDate dateTo,
        String reason,
        String status
) {
}
