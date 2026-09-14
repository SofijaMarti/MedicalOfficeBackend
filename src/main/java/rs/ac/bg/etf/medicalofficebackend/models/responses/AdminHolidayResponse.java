package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalDate;

public record AdminHolidayResponse(
        Integer id,
        LocalDate holidayDate,
        String reason,
        String officeName
) {
}
