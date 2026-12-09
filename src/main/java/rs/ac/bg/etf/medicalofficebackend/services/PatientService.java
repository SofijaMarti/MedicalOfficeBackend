package rs.ac.bg.etf.medicalofficebackend.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.etf.medicalofficebackend.exceptions.BookingException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.ResourceNotFoundException;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Appointment;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Diagnosis;
import rs.ac.bg.etf.medicalofficebackend.models.entities.DoctorProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctoroffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalreport;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Notification;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Patientallergy;
import rs.ac.bg.etf.medicalofficebackend.models.entities.PatientProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Rating;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Specialization;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Therapy;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.models.requests.BookAppointmentRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.ChangePasswordRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.UpdatePatientProfileRequest;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AllergyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DiagnosisResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.HealthOverviewPoint;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PatientProfileResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ReportResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.SpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.TherapyResponse;
import rs.ac.bg.etf.medicalofficebackend.repositories.AppointmentRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DiagnosisRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalreportRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.NotificationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientallergyRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.RatingRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.SpecializationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.TherapyRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PatientService {

    private static final String CANCELLED = "CANCELLED";
    private static final String ACTIVE = "ACTIVE";

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorofficeRepository doctorofficeRepository;
    private final SpecializationRepository specializationRepository;
    private final AppointmentRepository appointmentRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final TherapyRepository therapyRepository;
    private final MedicalreportRepository medicalreportRepository;
    private final RatingRepository ratingRepository;
    private final NotificationRepository notificationRepository;
    private final PatientallergyRepository patientallergyRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientService(UserRepository userRepository, PatientProfileRepository patientProfileRepository,
                           DoctorProfileRepository doctorProfileRepository, DoctorofficeRepository doctorofficeRepository,
                           SpecializationRepository specializationRepository, AppointmentRepository appointmentRepository,
                           DiagnosisRepository diagnosisRepository, TherapyRepository therapyRepository,
                           MedicalreportRepository medicalreportRepository, RatingRepository ratingRepository,
                           NotificationRepository notificationRepository, PatientallergyRepository patientallergyRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.doctorofficeRepository = doctorofficeRepository;
        this.specializationRepository = specializationRepository;
        this.appointmentRepository = appointmentRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.therapyRepository = therapyRepository;
        this.medicalreportRepository = medicalreportRepository;
        this.ratingRepository = ratingRepository;
        this.notificationRepository = notificationRepository;
        this.patientallergyRepository = patientallergyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<SpecializationResponse> getSpecializations() {
        return specializationRepository.findAll().stream()
                .map(s -> new SpecializationResponse(s.getId(), s.getName()))
                .toList();
    }

    public List<DoctorSummaryResponse> getDoctors(Integer specializationId) {
        return doctorProfileRepository.findAll().stream()
                .filter(dp -> ACTIVE.equals(dp.getStatus()))
                .filter(dp -> specializationId == null || specializationId.equals(dp.getSpecialization().getId()))
                .map(this::toDoctorSummary)
                .toList();
    }

    private DoctorSummaryResponse toDoctorSummary(DoctorProfile doctorProfile) {
        User doctorUser = doctorProfile.getUsers();
        Specialization specialization = doctorProfile.getSpecialization();
        long reviewCount = ratingRepository.countByDoctorId(doctorUser.getId());
        Double avgRating = ratingRepository.averageRatingByDoctorId(doctorUser.getId());
        BigDecimal averageRating = avgRating != null
                ? BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctorUser.getId());
        String officeName = doctoroffice != null ? doctoroffice.getMedicalOffice().getName() : null;
        String officeAddress = doctoroffice != null ? doctoroffice.getMedicalOffice().getAddress() : null;
        String officeCity = doctoroffice != null ? doctoroffice.getMedicalOffice().getCity() : null;
        return new DoctorSummaryResponse(
                doctorUser.getId(),
                doctorUser.getFirstName(),
                doctorUser.getLastName(),
                specialization.getId(),
                specialization.getName(),
                averageRating,
                reviewCount,
                officeName,
                officeAddress,
                officeCity
        );
    }

    public List<AppointmentResponse> getAppointments(String email) {
        User patient = getUserByEmail(email);
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescStartTimeDesc(patient.getId()).stream()
                .map(this::toAppointmentResponse)
                .toList();
    }

    private AppointmentResponse toAppointmentResponse(Appointment appointment) {
        User doctor = appointment.getDoctor();
        DoctorProfile doctorProfile = doctorProfileRepository.findById(doctor.getId()).orElse(null);
        String specializationName = doctorProfile != null ? doctorProfile.getSpecialization().getName() : null;
        return new AppointmentResponse(
                appointment.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                specializationName,
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getReason(),
                appointment.getStatus()
        );
    }

    @Transactional
    public AppointmentResponse bookAppointment(String email, BookAppointmentRequest request) throws BookingException {
        User patient = getUserByEmail(email);
        DoctorProfile doctorProfile = doctorProfileRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new BookingException("Selected doctor does not exist."));

        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(request.getDoctorId());
        if (doctoroffice == null) {
            throw new BookingException("The selected doctor has no office assigned.");
        }

        LocalTime startTime = request.getStartTime();
        LocalTime endTime = startTime.plusMinutes(30);

        boolean conflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndStartTimeAndStatusNot(
                request.getDoctorId(), request.getAppointmentDate(), startTime, CANCELLED);
        if (conflict) {
            throw new BookingException("The selected doctor already has an appointment at this time.");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctorProfile.getUsers());
        appointment.setMedicalOffice(doctoroffice.getMedicalOffice());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setReason(request.getReason());
        appointment.setStatus("PENDING");
        appointment.setCreatedAt(Instant.now());
        appointment = appointmentRepository.save(appointment);

        return toAppointmentResponse(appointment);
    }

    public List<DiagnosisResponse> getDiagnoses(String email) {
        User patient = getUserByEmail(email);
        return diagnosisRepository.findByAppointment_Patient_IdOrderByCreatedAtDesc(patient.getId()).stream()
                .map(this::toDiagnosisResponse)
                .toList();
    }

    private DiagnosisResponse toDiagnosisResponse(Diagnosis diagnosis) {
        Appointment appointment = diagnosis.getAppointment();
        User doctor = appointment.getDoctor();
        return new DiagnosisResponse(
                diagnosis.getId(),
                diagnosis.getName(),
                diagnosis.getDescription(),
                appointment.getAppointmentDate(),
                doctor.getFirstName(),
                doctor.getLastName()
        );
    }

    public List<TherapyResponse> getTherapies(String email, String status) {
        User patient = getUserByEmail(email);
        List<Therapy> therapies = status != null
                ? therapyRepository.findByDiagnosis_Appointment_Patient_IdAndStatusOrderByStartDateDesc(patient.getId(), status)
                : therapyRepository.findByDiagnosis_Appointment_Patient_IdOrderByStartDateDesc(patient.getId());
        return therapies.stream().map(this::toTherapyResponse).toList();
    }

    private TherapyResponse toTherapyResponse(Therapy therapy) {
        return new TherapyResponse(
                therapy.getId(),
                therapy.getName(),
                therapy.getDosage(),
                therapy.getFrequency(),
                therapy.getStartDate(),
                therapy.getEndDate(),
                therapy.getStatus()
        );
    }

    public List<ReportResponse> getReports(String email) {
        User patient = getUserByEmail(email);
        return medicalreportRepository.findByAppointment_Patient_IdOrderByCreatedAtDesc(patient.getId()).stream()
                .map(this::toReportResponse)
                .toList();
    }

    private ReportResponse toReportResponse(Medicalreport report) {
        Appointment appointment = report.getAppointment();
        User doctor = appointment.getDoctor();
        return new ReportResponse(
                report.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                appointment.getAppointmentDate(),
                report.getNotes(),
                report.getCreatedAt()
        );
    }

    public byte[] getReportFileContent(String email, Integer reportId) {
        User patient = getUserByEmail(email);
        Medicalreport report = medicalreportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        Appointment appointment = report.getAppointment();
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new ResourceNotFoundException("Report not found");
        }

        User doctor = appointment.getDoctor();
        String content = "Medical Report\n"
                + "================\n"
                + "Patient: " + patient.getFirstName() + " " + patient.getLastName() + "\n"
                + "Doctor: Dr. " + doctor.getFirstName() + " " + doctor.getLastName() + "\n"
                + "Date: " + appointment.getAppointmentDate() + "\n"
                + "Reason: " + (appointment.getReason() != null ? appointment.getReason() : "-") + "\n\n"
                + "Notes:\n" + (report.getNotes() != null ? report.getNotes() : "-") + "\n";

        return content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public PatientProfileResponse getProfile(String email) {
        User user = getUserByEmail(email);
        PatientProfile patientProfile = patientProfileRepository.findById(user.getId()).orElse(null);
        return new PatientProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                patientProfile != null ? patientProfile.getAddress() : null,
                patientProfile != null ? patientProfile.getCity() : null,
                patientProfile != null ? patientProfile.getDateOfBirth() : null,
                patientProfile != null ? patientProfile.getGender() : null,
                patientProfile != null ? patientProfile.getJmbg() : null
        );
    }

    public List<AllergyResponse> getAllergies(String email) {
        User patient = getUserByEmail(email);
        return patientallergyRepository.findByPatientId(patient.getId()).stream()
                .map(a -> new AllergyResponse(a.getId(), a.getAllergyName(), a.getDescription()))
                .toList();
    }

    public List<NotificationResponse> getNotifications(String email) {
        User patient = getUserByEmail(email);
        return notificationRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId()).stream()
                .map(this::toNotificationResponse)
                .toList();
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) throws InvalidCredentialsException {
        User user = getUserByEmail(email);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public PatientProfileResponse updateProfile(String email, UpdatePatientProfileRequest request) {
        User user = getUserByEmail(email);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        userRepository.save(user);

        PatientProfile patientProfile = patientProfileRepository.findById(user.getId()).orElseGet(() -> {
            PatientProfile newProfile = new PatientProfile();
            newProfile.setUsers(user);
            return newProfile;
        });
        patientProfile.setAddress(request.getAddress());
        patientProfile.setCity(request.getCity());
        patientProfile.setDateOfBirth(request.getDateOfBirth());
        patientProfile.setGender(request.getGender());
        patientProfileRepository.save(patientProfile);

        return getProfile(email);
    }

    public long getUnreadNotificationsCount(String email) {
        User patient = getUserByEmail(email);
        return notificationRepository.countByPatientIdAndIsReadFalse(patient.getId());
    }

    @Transactional
    public void markNotificationRead(String email, Integer notificationId) {
        User patient = getUserByEmail(email);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (notification.getPatient() == null || !notification.getPatient().getId().equals(patient.getId())) {
            throw new ResourceNotFoundException("Notification not found.");
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    private List<HealthOverviewPoint> buildHealthOverview(List<Diagnosis> diagnoses, List<Therapy> completedTherapies) {
        List<HealthOverviewPoint> points = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate monthDate = now.minusMonths(i);
            YearMonth yearMonth = YearMonth.from(monthDate);

            long newDiagnosesCount = diagnoses.stream()
                    .filter(d -> d.getCreatedAt() != null
                            && YearMonth.from(d.getCreatedAt().atZone(ZoneId.systemDefault())).equals(yearMonth))
                    .count();

            long completedTherapiesCount = completedTherapies.stream()
                    .filter(t -> t.getEndDate() != null
                            && t.getEndDate().isBefore(now)
                            && YearMonth.from(t.getEndDate()).equals(yearMonth))
                    .count();

            String monthLabel = monthDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(new HealthOverviewPoint(monthLabel, completedTherapiesCount, newDiagnosesCount));
        }
        return points;
    }

    private NotificationResponse toNotificationResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                Boolean.TRUE.equals(notification.getIsRead()),
                notification.getCreatedAt()
        );
    }

    public DashboardResponse getDashboard(String email) {
        User patient = getUserByEmail(email);
        Integer patientId = patient.getId();

        List<AppointmentResponse> upcomingAppointments = appointmentRepository
                .findByPatientIdAndAppointmentDateGreaterThanEqualOrderByAppointmentDateAscStartTimeAsc(patientId, LocalDate.now())
                .stream()
                .map(this::toAppointmentResponse)
                .limit(3)
                .toList();

        List<DiagnosisResponse> recentDiagnoses = diagnosisRepository
                .findByAppointment_Patient_IdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::toDiagnosisResponse)
                .limit(3)
                .toList();

        List<Therapy> activeTherapyEntities = therapyRepository
                .findByDiagnosis_Appointment_Patient_IdAndStatusOrderByStartDateDesc(patientId, ACTIVE);
        List<TherapyResponse> activeTherapies = activeTherapyEntities.stream()
                .map(this::toTherapyResponse)
                .limit(3)
                .toList();

        List<ReportResponse> recentReports = medicalreportRepository
                .findByAppointment_Patient_IdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::toReportResponse)
                .limit(3)
                .toList();

        long upcomingCount = appointmentRepository
                .findByPatientIdAndAppointmentDateGreaterThanEqualOrderByAppointmentDateAscStartTimeAsc(patientId, LocalDate.now())
                .size();
        List<Diagnosis> allDiagnoses = diagnosisRepository.findByAppointment_Patient_IdOrderByCreatedAtDesc(patientId);
        long diagnosesCount = allDiagnoses.size();
        long reportsCount = medicalreportRepository.findByAppointment_Patient_IdOrderByCreatedAtDesc(patientId).size();

        List<Therapy> completedTherapies = therapyRepository
                .findByDiagnosis_Appointment_Patient_IdAndStatusOrderByStartDateDesc(patientId, "COMPLETED");
        List<HealthOverviewPoint> healthOverview = buildHealthOverview(allDiagnoses, completedTherapies);

        List<Rating> ratingsGiven = ratingRepository.findByPatientId(patientId);
        Double averageRatingGiven = ratingsGiven.isEmpty() ? null : ratingsGiven.stream()
                .mapToInt(Rating::getRating)
                .average()
                .orElse(0);

        long unreadNotificationsCount = notificationRepository.countByPatientIdAndIsReadFalse(patientId);
        List<NotificationResponse> recentNotifications = notificationRepository
                .findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::toNotificationResponse)
                .limit(3)
                .toList();

        return new DashboardResponse(
                upcomingCount,
                activeTherapyEntities.size(),
                diagnosesCount,
                reportsCount,
                averageRatingGiven,
                ratingsGiven.size(),
                unreadNotificationsCount,
                upcomingAppointments,
                recentDiagnoses,
                activeTherapies,
                recentReports,
                recentNotifications,
                healthOverview
        );
    }
}
