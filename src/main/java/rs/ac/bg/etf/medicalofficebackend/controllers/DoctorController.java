package rs.ac.bg.etf.medicalofficebackend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.etf.medicalofficebackend.exceptions.BookingException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddDiagnosisRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddPatientRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddTherapyRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddVitalSignRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ChangePasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.CreateAppointmentRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.RequestLeaveRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.UpdateAppointmentStatusRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.UpdateDoctorProfileRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.WorkingHourEntry;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ChartPointResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorAppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorDashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorDiagnosisResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorHeaderResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorLeaveRequestResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorNoteResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorPatientAllergyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorPatientResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorProfileResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorRatingsOverviewResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorReportResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorTherapyRecordResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorTherapyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorVitalSignResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PatientSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.VisitHistoryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.WorkingHourResponse;
import rs.ac.bg.etf.medicalofficebackend.services.DoctorService;

import java.util.List;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/header")
    public ResponseEntity<DoctorHeaderResponse> getHeader(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getHeader(authentication.getName()));
    }

    @GetMapping("/profile")
    public ResponseEntity<DoctorProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<DoctorProfileResponse> updateProfile(
            @Valid @RequestBody UpdateDoctorProfileRequest request, Authentication authentication) {
        return ResponseEntity.ok(doctorService.updateProfile(authentication.getName(), request));
    }

    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request, Authentication authentication) throws InvalidCredentialsException {
        doctorService.changePassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/working-hours")
    public ResponseEntity<List<WorkingHourResponse>> getWorkingHours(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getWorkingHours(authentication.getName()));
    }

    @PutMapping("/working-hours")
    public ResponseEntity<List<WorkingHourResponse>> updateWorkingHours(
            @RequestBody List<WorkingHourEntry> entries, Authentication authentication) {
        return ResponseEntity.ok(doctorService.updateWorkingHours(authentication.getName(), entries));
    }

    @GetMapping("/therapies")
    public ResponseEntity<List<DoctorTherapyResponse>> getTherapies(
            @RequestParam String status, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getTherapies(authentication.getName(), status));
    }

    @GetMapping("/patients")
    public ResponseEntity<List<PatientSummaryResponse>> getPatients() {
        return ResponseEntity.ok(doctorService.getPatients());
    }

    @PostMapping("/patients")
    public ResponseEntity<PatientSummaryResponse> addPatient(
            @Valid @RequestBody AddPatientRequest request) throws EmailAlreadyInUseException, DuplicateFieldException {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.addPatient(request));
    }

    @GetMapping("/patients/mine")
    public ResponseEntity<List<DoctorPatientResponse>> getMyPatients(
            @RequestParam(required = false) String search, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getMyPatients(authentication.getName(), search));
    }

    @GetMapping("/patients/{id}/visit-history")
    public ResponseEntity<List<VisitHistoryResponse>> getVisitHistory(
            @PathVariable Integer id, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getVisitHistory(authentication.getName(), id));
    }

    @GetMapping("/patients/allergies")
    public ResponseEntity<List<DoctorPatientAllergyResponse>> getPatientAllergies(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getPatientAllergies(authentication.getName()));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<DoctorAppointmentResponse>> getAppointments(
            @RequestParam(required = false) String status, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getAppointments(authentication.getName(), status));
    }

    @PostMapping("/appointments")
    public ResponseEntity<DoctorAppointmentResponse> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request, Authentication authentication) throws BookingException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.createAppointment(authentication.getName(), request));
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<DoctorAppointmentResponse> updateAppointmentStatus(
            @PathVariable Integer id, @Valid @RequestBody UpdateAppointmentStatusRequest request, Authentication authentication) {
        return ResponseEntity.ok(doctorService.updateAppointmentStatus(authentication.getName(), id, request));
    }

    @GetMapping("/diagnoses")
    public ResponseEntity<List<DoctorDiagnosisResponse>> getDiagnoses(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getDiagnoses(authentication.getName()));
    }

    @PostMapping("/diagnoses")
    public ResponseEntity<DoctorDiagnosisResponse> addDiagnosis(
            @Valid @RequestBody AddDiagnosisRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.addDiagnosis(authentication.getName(), request));
    }

    @GetMapping("/vital-signs")
    public ResponseEntity<List<DoctorVitalSignResponse>> getVitalSigns(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getVitalSigns(authentication.getName()));
    }

    @PostMapping("/vital-signs")
    public ResponseEntity<DoctorVitalSignResponse> addVitalSign(
            @Valid @RequestBody AddVitalSignRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.addVitalSign(authentication.getName(), request));
    }

    @GetMapping("/notes")
    public ResponseEntity<List<DoctorNoteResponse>> getNotes(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getNotes(authentication.getName()));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<DoctorReportResponse>> getReports(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getReports(authentication.getName()));
    }

    @GetMapping("/reports/{id}/download")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Integer id, Authentication authentication) {
        byte[] content = doctorService.getReportFileContent(authentication.getName(), id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report-" + id + ".txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(content);
    }

    @GetMapping("/therapy-records")
    public ResponseEntity<List<DoctorTherapyRecordResponse>> getTherapyRecords(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getTherapyRecords(authentication.getName()));
    }

    @PostMapping("/therapies")
    public ResponseEntity<DoctorTherapyRecordResponse> addTherapy(
            @Valid @RequestBody AddTherapyRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.addTherapy(authentication.getName(), request));
    }

    @GetMapping("/leave-requests")
    public ResponseEntity<List<DoctorLeaveRequestResponse>> getLeaveRequests(
            @RequestParam(required = false) String status, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getLeaveRequests(authentication.getName(), status));
    }

    @PostMapping("/leave-requests")
    public ResponseEntity<DoctorLeaveRequestResponse> requestLeave(
            @Valid @RequestBody RequestLeaveRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.requestLeave(authentication.getName(), request));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getNotifications(authentication.getName()));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markNotificationRead(@PathVariable Integer id, Authentication authentication) {
        doctorService.markNotificationRead(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DoctorDashboardResponse> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getDashboard(authentication.getName()));
    }

    @GetMapping("/ratings-reviews")
    public ResponseEntity<DoctorRatingsOverviewResponse> getRatingsOverview(Authentication authentication) {
        return ResponseEntity.ok(doctorService.getRatingsOverview(authentication.getName()));
    }

    @GetMapping("/appointments/chart")
    public ResponseEntity<List<ChartPointResponse>> getAppointmentsChart(
            @RequestParam(defaultValue = "week") String period, Authentication authentication) {
        return ResponseEntity.ok(doctorService.getAppointmentsChart(authentication.getName(), period));
    }
}
