package rs.ac.bg.etf.medicalofficebackend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.etf.medicalofficebackend.exceptions.BookingException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.models.requests.BookAppointmentRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ChangePasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.UpdatePatientProfileRequest;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AllergyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DiagnosisResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PatientProfileResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ReportResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.SpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.TherapyResponse;
import rs.ac.bg.etf.medicalofficebackend.services.PatientService;

import java.util.List;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/specializations")
    public ResponseEntity<List<SpecializationResponse>> getSpecializations() {
        return ResponseEntity.ok(patientService.getSpecializations());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorSummaryResponse>> getDoctors(
            @RequestParam(required = false) Integer specializationId) {
        return ResponseEntity.ok(patientService.getDoctors(specializationId));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponse>> getAppointments(Authentication authentication) {
        return ResponseEntity.ok(patientService.getAppointments(authentication.getName()));
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody BookAppointmentRequest request, Authentication authentication) throws BookingException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(patientService.bookAppointment(authentication.getName(), request));
    }

    @GetMapping("/diagnoses")
    public ResponseEntity<List<DiagnosisResponse>> getDiagnoses(Authentication authentication) {
        return ResponseEntity.ok(patientService.getDiagnoses(authentication.getName()));
    }

    @GetMapping("/therapies")
    public ResponseEntity<List<TherapyResponse>> getTherapies(
            @RequestParam(required = false) String status, Authentication authentication) {
        return ResponseEntity.ok(patientService.getTherapies(authentication.getName(), status));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getReports(Authentication authentication) {
        return ResponseEntity.ok(patientService.getReports(authentication.getName()));
    }

    @GetMapping("/reports/{id}/download")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Integer id, Authentication authentication) {
        byte[] content = patientService.getReportFileContent(authentication.getName(), id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report-" + id + ".txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(content);
    }

    @GetMapping("/profile")
    public ResponseEntity<PatientProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(patientService.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<PatientProfileResponse> updateProfile(
            @Valid @RequestBody UpdatePatientProfileRequest request, Authentication authentication) {
        return ResponseEntity.ok(patientService.updateProfile(authentication.getName(), request));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(patientService.getDashboard(authentication.getName()));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Long> getUnreadNotificationsCount(Authentication authentication) {
        return ResponseEntity.ok(patientService.getUnreadNotificationsCount(authentication.getName()));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        return ResponseEntity.ok(patientService.getNotifications(authentication.getName()));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markNotificationRead(@PathVariable Integer id, Authentication authentication) {
        patientService.markNotificationRead(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/allergies")
    public ResponseEntity<List<AllergyResponse>> getAllergies(Authentication authentication) {
        return ResponseEntity.ok(patientService.getAllergies(authentication.getName()));
    }

    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request, Authentication authentication) throws InvalidCredentialsException {
        patientService.changePassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}
