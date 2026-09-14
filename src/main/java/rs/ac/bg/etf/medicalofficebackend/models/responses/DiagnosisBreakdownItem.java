package rs.ac.bg.etf.medicalofficebackend.models.responses;

public record DiagnosisBreakdownItem(
        String name,
        long count,
        double percentage
) {
}
