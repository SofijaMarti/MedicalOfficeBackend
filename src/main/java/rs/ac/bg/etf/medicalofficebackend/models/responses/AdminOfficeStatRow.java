package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record AdminOfficeStatRow(
        String officeName,
        String city,
        long doctorCount,
        long appointmentCount
) {
}
