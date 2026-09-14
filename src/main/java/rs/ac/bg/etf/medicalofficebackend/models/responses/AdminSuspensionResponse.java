package rs.ac.bg.etf.medicalofficebackend.models.responses;

import java.time.Instant;

public record AdminSuspensionResponse(
        Integer id,
        Integer doctorId,
        String doctorFirstName,
        String doctorLastName,
        String reason,
        Instant startDate,
        Instant endDate,
        String status
) {
}
