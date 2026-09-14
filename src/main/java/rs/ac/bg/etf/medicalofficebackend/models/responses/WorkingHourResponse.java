package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.LocalTime;

public record WorkingHourResponse(
        String dayOfWeek,
        LocalTime timeFrom,
        LocalTime timeTo
) {
}
