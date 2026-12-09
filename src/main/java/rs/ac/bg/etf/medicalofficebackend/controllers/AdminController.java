package rs.ac.bg.etf.medicalofficebackend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddDoctorRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddOfficeRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.SpecializationRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.SuspendDoctorRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.WorkingHourEntry;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminAppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminAppointmentStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDoctorResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDoctorStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminHolidayResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminNonWorkingDayResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOccupancyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeLocationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminPatientResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminPatientStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminSpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminSuspensionResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.WorkingHourResponse;
import rs.ac.bg.etf.medicalofficebackend.services.AdminService;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<AdminDoctorResponse>> getDoctors(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getDoctors(search));
    }

    @PostMapping("/doctors")
    public ResponseEntity<AdminDoctorResponse> addDoctor(@Valid @RequestBody AddDoctorRequest request)
            throws EmailAlreadyInUseException, DuplicateFieldException {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addDoctor(request));
    }

    @PostMapping("/doctors/{id}/suspend")
    public ResponseEntity<Void> suspendDoctor(@PathVariable Integer id,
                                               @Valid @RequestBody SuspendDoctorRequest request,
                                               Authentication authentication) {
        adminService.suspendDoctor(authentication.getName(), id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/doctors/{id}/reinstate")
    public ResponseEntity<Void> reinstateDoctor(@PathVariable Integer id) {
        adminService.reinstateDoctor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/doctors/{id}/working-hours")
    public ResponseEntity<List<WorkingHourResponse>> getDoctorWorkingHours(@PathVariable Integer id) {
        return ResponseEntity.ok(adminService.getDoctorWorkingHours(id));
    }

    @GetMapping("/suspensions")
    public ResponseEntity<List<AdminSuspensionResponse>> getSuspensions() {
        return ResponseEntity.ok(adminService.getSuspensions());
    }

    @GetMapping("/non-working-days")
    public ResponseEntity<List<AdminNonWorkingDayResponse>> getNonWorkingDays() {
        return ResponseEntity.ok(adminService.getNonWorkingDays());
    }

    @GetMapping("/patients")
    public ResponseEntity<List<AdminPatientResponse>> getPatients(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getPatients(search));
    }

    @GetMapping("/offices")
    public ResponseEntity<List<AdminOfficeResponse>> getOffices(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getOffices(search));
    }

    @PostMapping("/offices")
    public ResponseEntity<AdminOfficeResponse> addOffice(@Valid @RequestBody AddOfficeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addOffice(request));
    }

    @DeleteMapping("/offices/{id}")
    public ResponseEntity<Void> deleteOffice(@PathVariable Integer id) {
        adminService.deleteOffice(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/offices/locations")
    public ResponseEntity<List<AdminOfficeLocationResponse>> getOfficeLocations() {
        return ResponseEntity.ok(adminService.getOfficeLocations());
    }

    @GetMapping("/offices/{id}/working-hours")
    public ResponseEntity<List<WorkingHourResponse>> getOfficeWorkingHours(@PathVariable Integer id) {
        return ResponseEntity.ok(adminService.getOfficeWorkingHours(id));
    }

    @PutMapping("/offices/{id}/working-hours")
    public ResponseEntity<List<WorkingHourResponse>> updateOfficeWorkingHours(
            @PathVariable Integer id, @RequestBody List<WorkingHourEntry> entries) {
        return ResponseEntity.ok(adminService.updateOfficeWorkingHours(id, entries));
    }

    @GetMapping("/holidays")
    public ResponseEntity<List<AdminHolidayResponse>> getHolidays() {
        return ResponseEntity.ok(adminService.getHolidays());
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AdminAppointmentResponse>> getAppointments(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getAppointments(search));
    }

    @GetMapping("/appointments/calendar")
    public ResponseEntity<List<AdminAppointmentResponse>> getCalendar(
            @RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(adminService.getCalendar(period));
    }

    @GetMapping("/appointments/occupancy")
    public ResponseEntity<List<AdminOccupancyResponse>> getOfficeOccupancy(
            @RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(adminService.getOfficeOccupancy(period));
    }

    @GetMapping("/specializations")
    public ResponseEntity<List<AdminSpecializationResponse>> getSpecializations() {
        return ResponseEntity.ok(adminService.getSpecializations());
    }

    @PostMapping("/specializations")
    public ResponseEntity<AdminSpecializationResponse> addSpecialization(@Valid @RequestBody SpecializationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addSpecialization(request));
    }

    @PutMapping("/specializations/{id}")
    public ResponseEntity<AdminSpecializationResponse> updateSpecialization(
            @PathVariable Integer id, @Valid @RequestBody SpecializationRequest request) {
        return ResponseEntity.ok(adminService.updateSpecialization(id, request));
    }

    @DeleteMapping("/specializations/{id}")
    public ResponseEntity<Void> deleteSpecialization(@PathVariable Integer id) {
        adminService.deleteSpecialization(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics/doctors")
    public ResponseEntity<AdminDoctorStatsResponse> getDoctorStats() {
        return ResponseEntity.ok(adminService.getDoctorStats());
    }

    @GetMapping("/statistics/patients")
    public ResponseEntity<AdminPatientStatsResponse> getPatientStats() {
        return ResponseEntity.ok(adminService.getPatientStats());
    }

    @GetMapping("/statistics/offices")
    public ResponseEntity<AdminOfficeStatsResponse> getOfficeStats() {
        return ResponseEntity.ok(adminService.getOfficeStats());
    }

    @GetMapping("/statistics/appointments")
    public ResponseEntity<AdminAppointmentStatsResponse> getAppointmentStats() {
        return ResponseEntity.ok(adminService.getAppointmentStats());
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        return ResponseEntity.ok(adminService.getNotifications(authentication.getName()));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Long> getUnreadNotificationsCount(Authentication authentication) {
        return ResponseEntity.ok(adminService.getUnreadNotificationsCount(authentication.getName()));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markNotificationRead(@PathVariable Integer id, Authentication authentication) {
        adminService.markNotificationRead(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
