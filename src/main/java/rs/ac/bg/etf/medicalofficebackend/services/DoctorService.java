package rs.ac.bg.etf.medicalofficebackend.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.etf.medicalofficebackend.exceptions.BookingException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.InvalidCredentialsException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.ResourceNotFoundException;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Appointment;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Diagnosis;
import rs.ac.bg.etf.medicalofficebackend.models.entities.DoctorProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctordayoff;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctoroffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctorschedule;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalreport;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Notification;
import rs.ac.bg.etf.medicalofficebackend.models.entities.PatientProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Patientallergy;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Rating;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Therapy;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Vitalsign;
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
import rs.ac.bg.etf.medicalofficebackend.models.responses.DiagnosisBreakdownItem;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorAppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorDashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorDiagnosisResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorHeaderResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorLeaveRequestResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorNoteResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorPatientAllergyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorPatientResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorProfileResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorRatingsOverviewResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorRecentPatientResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorReportResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorReviewResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorTherapyRecordResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorTherapyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.DoctorVitalSignResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PatientSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.VisitHistoryResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.WorkingHourResponse;
import rs.ac.bg.etf.medicalofficebackend.repositories.AppointmentRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DiagnosisRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctordayoffRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorscheduleRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalreportRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.NotificationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientallergyRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.RatingRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.TherapyRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.VitalsignRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DoctorService {

    private static final String CANCELLED = "CANCELLED";
    private static final String COMPLETED = "COMPLETED";
    private static final String PENDING = "PENDING";
    private static final int RECENT_REVIEWS_LIMIT = 3;
    private static final int RECENT_PATIENTS_LIMIT = 5;
    private static final int DIAGNOSIS_BREAKDOWN_TOP_N = 4;
    private static final List<String> WEEK_DAYS = List.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"
    );

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final RatingRepository ratingRepository;
    private final NotificationRepository notificationRepository;
    private final DoctordayoffRepository doctordayoffRepository;
    private final DoctorofficeRepository doctorofficeRepository;
    private final DoctorscheduleRepository doctorscheduleRepository;
    private final TherapyRepository therapyRepository;
    private final VitalsignRepository vitalsignRepository;
    private final MedicalreportRepository medicalreportRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PatientallergyRepository patientallergyRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(UserRepository userRepository, DoctorProfileRepository doctorProfileRepository,
                          AppointmentRepository appointmentRepository, DiagnosisRepository diagnosisRepository,
                          RatingRepository ratingRepository, NotificationRepository notificationRepository,
                          DoctordayoffRepository doctordayoffRepository, DoctorofficeRepository doctorofficeRepository,
                          DoctorscheduleRepository doctorscheduleRepository, TherapyRepository therapyRepository,
                          VitalsignRepository vitalsignRepository, MedicalreportRepository medicalreportRepository,
                          PatientProfileRepository patientProfileRepository, PatientallergyRepository patientallergyRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.appointmentRepository = appointmentRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.ratingRepository = ratingRepository;
        this.notificationRepository = notificationRepository;
        this.doctordayoffRepository = doctordayoffRepository;
        this.doctorofficeRepository = doctorofficeRepository;
        this.doctorscheduleRepository = doctorscheduleRepository;
        this.therapyRepository = therapyRepository;
        this.vitalsignRepository = vitalsignRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.patientallergyRepository = patientallergyRepository;
        this.medicalreportRepository = medicalreportRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    private String getSpecializationName(Integer doctorId) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorId).orElse(null);
        return profile != null ? profile.getSpecialization().getName() : null;
    }

    public DoctorHeaderResponse getHeader(String email) {
        User doctor = getUserByEmail(email);
        long unreadCount = notificationRepository.countByDoctorIdAndIsReadFalse(doctor.getId());
        return new DoctorHeaderResponse(
                doctor.getFirstName(),
                doctor.getLastName(),
                getSpecializationName(doctor.getId()),
                unreadCount
        );
    }

    public List<NotificationResponse> getNotifications(String email) {
        User doctor = getUserByEmail(email);
        return notificationRepository.findByDoctorIdOrderByCreatedAtDesc(doctor.getId()).stream()
                .map(this::toNotificationResponse)
                .toList();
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

    @Transactional
    public void markNotificationRead(String email, Integer notificationId) {
        User doctor = getUserByEmail(email);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (notification.getDoctor() == null || !notification.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Notification not found.");
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    public DoctorProfileResponse getProfile(String email) {
        User doctor = getUserByEmail(email);
        DoctorProfile profile = doctorProfileRepository.findById(doctor.getId()).orElse(null);
        return new DoctorProfileResponse(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getEmail(),
                doctor.getPhone(),
                profile != null ? profile.getSpecialization().getName() : null,
                profile != null ? profile.getBiography() : null
        );
    }

    @Transactional
    public DoctorProfileResponse updateProfile(String email, UpdateDoctorProfileRequest request) {
        User doctor = getUserByEmail(email);
        doctor.setFirstName(request.getFirstName());
        doctor.setLastName(request.getLastName());
        doctor.setPhone(request.getPhone());
        userRepository.save(doctor);

        DoctorProfile profile = doctorProfileRepository.findById(doctor.getId()).orElse(null);
        if (profile != null) {
            profile.setBiography(request.getBiography());
            doctorProfileRepository.save(profile);
        }
        return getProfile(email);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) throws InvalidCredentialsException {
        User doctor = getUserByEmail(email);
        if (!passwordEncoder.matches(request.getCurrentPassword(), doctor.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }
        doctor.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(doctor);
    }

    public List<WorkingHourResponse> getWorkingHours(String email) {
        User doctor = getUserByEmail(email);
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctor.getId());
        Map<String, Doctorschedule> byDay = doctoroffice != null
                ? doctorscheduleRepository.findByDoctorOfficeId(doctoroffice.getId()).stream()
                        .collect(java.util.stream.Collectors.toMap(Doctorschedule::getDayOfWeek, s -> s))
                : Map.of();

        return WEEK_DAYS.stream()
                .map(day -> {
                    Doctorschedule schedule = byDay.get(day);
                    return new WorkingHourResponse(
                            day,
                            schedule != null ? schedule.getTimeFrom() : null,
                            schedule != null ? schedule.getTimeTo() : null
                    );
                })
                .toList();
    }

    @Transactional
    public List<WorkingHourResponse> updateWorkingHours(String email, List<WorkingHourEntry> entries) {
        User doctor = getUserByEmail(email);
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctor.getId());
        if (doctoroffice == null) {
            throw new ResourceNotFoundException("No medical office is assigned to this doctor yet.");
        }

        Map<String, Doctorschedule> byDay = doctorscheduleRepository.findByDoctorOfficeId(doctoroffice.getId()).stream()
                .collect(java.util.stream.Collectors.toMap(Doctorschedule::getDayOfWeek, s -> s));

        for (WorkingHourEntry entry : entries) {
            if (!WEEK_DAYS.contains(entry.getDayOfWeek())) {
                continue;
            }
            Doctorschedule existing = byDay.get(entry.getDayOfWeek());
            boolean hasHours = entry.getTimeFrom() != null && entry.getTimeTo() != null;
            if (hasHours) {
                Doctorschedule schedule = existing != null ? existing : new Doctorschedule();
                schedule.setDoctorOffice(doctoroffice);
                schedule.setDayOfWeek(entry.getDayOfWeek());
                schedule.setTimeFrom(entry.getTimeFrom());
                schedule.setTimeTo(entry.getTimeTo());
                doctorscheduleRepository.save(schedule);
            } else if (existing != null) {
                doctorscheduleRepository.delete(existing);
            }
        }

        return getWorkingHours(email);
    }

    public List<DoctorTherapyResponse> getTherapies(String email, String status) {
        User doctor = getUserByEmail(email);
        return therapyRepository
                .findByDiagnosis_Appointment_Doctor_IdAndStatusOrderByStartDateDesc(doctor.getId(), status).stream()
                .map(this::toDoctorTherapyResponse)
                .toList();
    }

    private DoctorTherapyResponse toDoctorTherapyResponse(Therapy therapy) {
        User patient = therapy.getDiagnosis().getAppointment().getPatient();
        return new DoctorTherapyResponse(
                therapy.getId(),
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                therapy.getName(),
                therapy.getStartDate(),
                therapy.getEndDate(),
                therapy.getStatus()
        );
    }

    public List<PatientSummaryResponse> getPatients() {
        return userRepository.findByRoleOrderByFirstNameAscLastNameAsc("PATIENT").stream()
                .map(p -> new PatientSummaryResponse(p.getId(), p.getFirstName(), p.getLastName(), p.getEmail()))
                .toList();
    }

    public List<DoctorPatientResponse> getMyPatients(String email, String search) {
        User doctor = getUserByEmail(email);
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;

        Map<Integer, Appointment> latestByPatient = new HashMap<>();
        for (Appointment appointment : appointmentRepository.findByDoctorId(doctor.getId())) {
            Integer patientId = appointment.getPatient().getId();
            Appointment existing = latestByPatient.get(patientId);
            if (existing == null || appointment.getAppointmentDate().isAfter(existing.getAppointmentDate())) {
                latestByPatient.put(patientId, appointment);
            }
        }

        return latestByPatient.values().stream()
                .filter(a -> matchesPatientSearch(a.getPatient(), normalizedSearch))
                .sorted(Comparator.comparing(a -> a.getPatient().getFirstName(), String.CASE_INSENSITIVE_ORDER))
                .map(this::toDoctorPatientResponse)
                .toList();
    }

    private boolean matchesPatientSearch(User patient, String normalizedSearch) {
        if (normalizedSearch == null || normalizedSearch.isEmpty()) {
            return true;
        }
        String fullName = (patient.getFirstName() + " " + patient.getLastName()).toLowerCase();
        String email = patient.getEmail() != null ? patient.getEmail().toLowerCase() : "";
        String phone = patient.getPhone() != null ? patient.getPhone().toLowerCase() : "";
        return fullName.contains(normalizedSearch) || email.contains(normalizedSearch) || phone.contains(normalizedSearch);
    }

    private DoctorPatientResponse toDoctorPatientResponse(Appointment lastAppointment) {
        User patient = lastAppointment.getPatient();
        PatientProfile profile = patientProfileRepository.findById(patient.getId()).orElse(null);
        return new DoctorPatientResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                profile != null ? profile.getDateOfBirth() : null,
                patient.getPhone(),
                patient.getEmail(),
                lastAppointment.getAppointmentDate()
        );
    }

    public List<VisitHistoryResponse> getVisitHistory(String email, Integer patientId) {
        User doctor = getUserByEmail(email);
        return appointmentRepository.findByDoctorId(doctor.getId()).stream()
                .filter(a -> a.getPatient().getId().equals(patientId))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate).reversed())
                .map(this::toVisitHistoryResponse)
                .toList();
    }

    private VisitHistoryResponse toVisitHistoryResponse(Appointment appointment) {
        String diagnosisNames = diagnosisRepository.findByAppointmentId(appointment.getId()).stream()
                .map(Diagnosis::getName)
                .collect(java.util.stream.Collectors.joining(", "));
        Medicalreport report = medicalreportRepository.findByAppointmentId(appointment.getId());
        return new VisitHistoryResponse(
                appointment.getAppointmentDate(),
                diagnosisNames.isEmpty() ? null : diagnosisNames,
                report != null ? report.getNotes() : null
        );
    }

    public List<DoctorPatientAllergyResponse> getPatientAllergies(String email) {
        User doctor = getUserByEmail(email);
        List<Integer> patientIds = appointmentRepository.findByDoctorId(doctor.getId()).stream()
                .map(a -> a.getPatient().getId())
                .distinct()
                .toList();
        if (patientIds.isEmpty()) {
            return List.of();
        }
        return patientallergyRepository.findByPatientIdIn(patientIds).stream()
                .map(this::toDoctorPatientAllergyResponse)
                .toList();
    }

    private DoctorPatientAllergyResponse toDoctorPatientAllergyResponse(Patientallergy allergy) {
        User patient = allergy.getPatient();
        return new DoctorPatientAllergyResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                allergy.getAllergyName(),
                allergy.getDescription()
        );
    }

    @Transactional
    public PatientSummaryResponse addPatient(AddPatientRequest request) throws EmailAlreadyInUseException, DuplicateFieldException {
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new EmailAlreadyInUseException("An account with this email already exists");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateFieldException("This username is already taken");
        }
        if (patientProfileRepository.existsByJmbg(request.getJmbg())) {
            throw new DuplicateFieldException("An account with this JMBG already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole("PATIENT");
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        PatientProfile profile = new PatientProfile();
        profile.setUsers(user);
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setAddress(request.getAddress());
        profile.setCity(request.getCity());
        profile.setJmbg(request.getJmbg());
        patientProfileRepository.save(profile);

        if (request.getAllergies() != null && !request.getAllergies().isBlank()) {
            for (String allergyName : request.getAllergies().split(",")) {
                String trimmed = allergyName.trim();
                if (!trimmed.isEmpty()) {
                    Patientallergy allergy = new Patientallergy();
                    allergy.setPatient(user);
                    allergy.setAllergyName(trimmed);
                    patientallergyRepository.save(allergy);
                }
            }
        }

        return new PatientSummaryResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail());
    }

    @Transactional
    public DoctorAppointmentResponse createAppointment(String email, CreateAppointmentRequest request) throws BookingException {
        User doctor = getUserByEmail(email);
        User patient = userRepository.findById(request.getPatientId())
                .filter(u -> "PATIENT".equals(u.getRole()))
                .orElseThrow(() -> new BookingException("Selected patient does not exist."));

        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctor.getId());
        if (doctoroffice == null) {
            throw new BookingException("You have no medical office assigned.");
        }

        LocalTime startTime = request.getStartTime();
        LocalTime endTime = startTime.plusMinutes(30);

        boolean conflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndStartTimeAndStatusNot(
                doctor.getId(), request.getAppointmentDate(), startTime, CANCELLED);
        if (conflict) {
            throw new BookingException("You already have an appointment at this time.");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setMedicalOffice(doctoroffice.getMedicalOffice());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setReason(request.getReason());
        appointment.setStatus(PENDING);
        appointment.setCreatedAt(Instant.now());
        appointment = appointmentRepository.save(appointment);

        return toDoctorAppointmentResponse(appointment);
    }

    @Transactional
    public DoctorAppointmentResponse updateAppointmentStatus(String email, Integer appointmentId, UpdateAppointmentStatusRequest request) {
        User doctor = getUserByEmail(email);
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Appointment not found.");
        }

        appointment.setStatus(request.getStatus());
        if (CANCELLED.equals(request.getStatus())) {
            appointment.setCancellationReason(request.getCancellationReason());
        }
        appointment = appointmentRepository.save(appointment);

        return toDoctorAppointmentResponse(appointment);
    }

    public List<DoctorAppointmentResponse> getAppointments(String email, String status) {
        User doctor = getUserByEmail(email);
        return appointmentRepository.findByDoctorId(doctor.getId()).stream()
                .filter(a -> status == null || status.equalsIgnoreCase(a.getStatus()))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate).reversed()
                        .thenComparing(Comparator.comparing(Appointment::getStartTime).reversed()))
                .map(this::toDoctorAppointmentResponse)
                .toList();
    }

    @Transactional
    public DoctorDiagnosisResponse addDiagnosis(String email, AddDiagnosisRequest request) {
        User doctor = getUserByEmail(email);
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Appointment not found.");
        }

        Diagnosis diagnosis = new Diagnosis();
        diagnosis.setAppointment(appointment);
        diagnosis.setName(request.getName());
        diagnosis.setDescription(request.getDescription());
        diagnosis.setCreatedAt(Instant.now());
        diagnosis = diagnosisRepository.save(diagnosis);

        return toDoctorDiagnosisResponse(diagnosis);
    }

    @Transactional
    public DoctorVitalSignResponse addVitalSign(String email, AddVitalSignRequest request) {
        User doctor = getUserByEmail(email);
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Appointment not found.");
        }

        Vitalsign vitalsign = new Vitalsign();
        vitalsign.setAppointment(appointment);
        vitalsign.setBloodPressure(request.getBloodPressure());
        vitalsign.setPulse(request.getPulse());
        vitalsign.setTemperature(request.getTemperature());
        vitalsign.setWeight(request.getWeight());
        vitalsign.setCreatedAt(Instant.now());
        vitalsign = vitalsignRepository.save(vitalsign);

        return toDoctorVitalSignResponse(vitalsign);
    }

    public List<DoctorDiagnosisResponse> getDiagnoses(String email) {
        User doctor = getUserByEmail(email);
        return diagnosisRepository.findByAppointment_Doctor_Id(doctor.getId()).stream()
                .sorted(Comparator.comparing((Diagnosis d) -> d.getAppointment().getAppointmentDate()).reversed())
                .map(this::toDoctorDiagnosisResponse)
                .toList();
    }

    private DoctorDiagnosisResponse toDoctorDiagnosisResponse(Diagnosis diagnosis) {
        Appointment appointment = diagnosis.getAppointment();
        User patient = appointment.getPatient();
        return new DoctorDiagnosisResponse(
                diagnosis.getId(),
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                diagnosis.getName(),
                diagnosis.getDescription(),
                appointment.getAppointmentDate()
        );
    }

    public List<DoctorVitalSignResponse> getVitalSigns(String email) {
        User doctor = getUserByEmail(email);
        return vitalsignRepository.findByAppointment_Doctor_Id(doctor.getId()).stream()
                .sorted(Comparator.comparing((Vitalsign v) -> v.getAppointment().getAppointmentDate()).reversed())
                .map(this::toDoctorVitalSignResponse)
                .toList();
    }

    private DoctorVitalSignResponse toDoctorVitalSignResponse(Vitalsign vitalsign) {
        Appointment appointment = vitalsign.getAppointment();
        User patient = appointment.getPatient();
        return new DoctorVitalSignResponse(
                vitalsign.getId(),
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                appointment.getAppointmentDate(),
                vitalsign.getBloodPressure(),
                vitalsign.getPulse(),
                vitalsign.getTemperature(),
                vitalsign.getWeight()
        );
    }

    public List<DoctorNoteResponse> getNotes(String email) {
        User doctor = getUserByEmail(email);
        return medicalreportRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctor.getId()).stream()
                .map(this::toDoctorNoteResponse)
                .toList();
    }

    private DoctorNoteResponse toDoctorNoteResponse(Medicalreport report) {
        Appointment appointment = report.getAppointment();
        User patient = appointment.getPatient();
        return new DoctorNoteResponse(
                report.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                appointment.getAppointmentDate(),
                report.getNotes(),
                report.getCreatedAt()
        );
    }

    public List<DoctorReportResponse> getReports(String email) {
        User doctor = getUserByEmail(email);
        return medicalreportRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctor.getId()).stream()
                .map(this::toDoctorReportResponse)
                .toList();
    }

    private DoctorReportResponse toDoctorReportResponse(Medicalreport report) {
        Appointment appointment = report.getAppointment();
        User patient = appointment.getPatient();
        return new DoctorReportResponse(
                report.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                appointment.getAppointmentDate(),
                report.getCreatedAt()
        );
    }

    public byte[] getReportFileContent(String email, Integer reportId) {
        User doctor = getUserByEmail(email);
        Medicalreport report = medicalreportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        Appointment appointment = report.getAppointment();
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Report not found");
        }

        User patient = appointment.getPatient();
        String content = "Medical Report\n"
                + "================\n"
                + "Patient: " + patient.getFirstName() + " " + patient.getLastName() + "\n"
                + "Doctor: Dr. " + doctor.getFirstName() + " " + doctor.getLastName() + "\n"
                + "Date: " + appointment.getAppointmentDate() + "\n"
                + "Reason: " + (appointment.getReason() != null ? appointment.getReason() : "-") + "\n\n"
                + "Notes:\n" + (report.getNotes() != null ? report.getNotes() : "-") + "\n";

        return content.getBytes(StandardCharsets.UTF_8);
    }

    public List<DoctorTherapyRecordResponse> getTherapyRecords(String email) {
        User doctor = getUserByEmail(email);
        return therapyRepository.findByDiagnosis_Appointment_Doctor_IdOrderByStartDateDesc(doctor.getId()).stream()
                .map(this::toDoctorTherapyRecordResponse)
                .toList();
    }

    private DoctorTherapyRecordResponse toDoctorTherapyRecordResponse(Therapy therapy) {
        Appointment appointment = therapy.getDiagnosis().getAppointment();
        User patient = appointment.getPatient();
        return new DoctorTherapyRecordResponse(
                therapy.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                therapy.getName(),
                therapy.getDiagnosis().getName(),
                therapy.getStatus()
        );
    }

    @Transactional
    public DoctorTherapyRecordResponse addTherapy(String email, AddTherapyRequest request) {
        User doctor = getUserByEmail(email);
        Diagnosis diagnosis = diagnosisRepository.findById(request.getDiagnosisId())
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis not found."));
        if (!diagnosis.getAppointment().getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Diagnosis not found.");
        }

        Therapy therapy = new Therapy();
        therapy.setDiagnosis(diagnosis);
        therapy.setName(request.getName());
        therapy.setDosage(request.getDosage());
        therapy.setFrequency(request.getFrequency());
        therapy.setStartDate(request.getStartDate());
        therapy.setEndDate(request.getEndDate());
        therapy.setDescription(request.getDescription());
        therapy.setStatus("ACTIVE");
        therapy.setCreatedAt(Instant.now());
        therapy = therapyRepository.save(therapy);

        return toDoctorTherapyRecordResponse(therapy);
    }

    public List<DoctorLeaveRequestResponse> getLeaveRequests(String email, String status) {
        User doctor = getUserByEmail(email);
        List<Doctordayoff> dayoffs = status != null
                ? doctordayoffRepository.findByDoctorIdAndStatusOrderByDateFromDesc(doctor.getId(), status)
                : doctordayoffRepository.findByDoctorIdOrderByDateFromDesc(doctor.getId());
        return dayoffs.stream().map(this::toDoctorLeaveRequestResponse).toList();
    }

    private DoctorLeaveRequestResponse toDoctorLeaveRequestResponse(Doctordayoff dayoff) {
        return new DoctorLeaveRequestResponse(
                dayoff.getId(),
                dayoff.getDateFrom(),
                dayoff.getDateTo(),
                dayoff.getReason(),
                dayoff.getStatus()
        );
    }

    @Transactional
    public DoctorLeaveRequestResponse requestLeave(String email, RequestLeaveRequest request) {
        User doctor = getUserByEmail(email);
        Doctordayoff dayoff = new Doctordayoff();
        dayoff.setDoctor(doctor);
        dayoff.setDateFrom(request.getDateFrom());
        dayoff.setDateTo(request.getDateTo());
        dayoff.setReason(request.getReason());
        dayoff.setStatus(PENDING);
        dayoff.setCreatedAt(Instant.now());
        dayoff = doctordayoffRepository.save(dayoff);
        return toDoctorLeaveRequestResponse(dayoff);
    }

    public DoctorDashboardResponse getDashboard(String email) {
        User doctor = getUserByEmail(email);
        Integer doctorId = doctor.getId();
        LocalDate today = LocalDate.now();

        List<Appointment> todayAppointmentEntities = appointmentRepository
                .findByDoctorIdAndAppointmentDateOrderByStartTimeAsc(doctorId, today).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .toList();

        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        List<Appointment> weekAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDateBetween(doctorId, weekStart, weekEnd);
        long completedThisWeekCount = weekAppointments.stream()
                .filter(a -> COMPLETED.equals(a.getStatus()))
                .count();

        List<Appointment> allAppointments = appointmentRepository.findByDoctorId(doctorId);
        long totalPatientsCount = allAppointments.stream()
                .map(a -> a.getPatient().getId())
                .distinct()
                .count();

        Double avgRatingRaw = ratingRepository.averageRatingByDoctorId(doctorId);
        BigDecimal averageRating = avgRatingRaw != null
                ? BigDecimal.valueOf(avgRatingRaw).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        long reviewCount = ratingRepository.countByDoctorId(doctorId);

        long pendingLeaveRequestsCount = doctordayoffRepository.countByDoctorIdAndStatus(doctorId, PENDING);

        List<DoctorAppointmentResponse> todayAppointments = todayAppointmentEntities.stream()
                .map(this::toDoctorAppointmentResponse)
                .toList();

        List<Diagnosis> doctorDiagnoses = diagnosisRepository.findByAppointment_Doctor_Id(doctorId);
        List<DiagnosisBreakdownItem> diagnosisBreakdown = buildDiagnosisBreakdown(doctorDiagnoses);

        List<DoctorRecentPatientResponse> recentPatients = buildRecentPatients(allAppointments);

        List<DoctorReviewResponse> recentReviews = ratingRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId).stream()
                .limit(RECENT_REVIEWS_LIMIT)
                .map(this::toDoctorReviewResponse)
                .toList();

        return new DoctorDashboardResponse(
                doctor.getFirstName(),
                doctor.getLastName(),
                getSpecializationName(doctorId),
                todayAppointmentEntities.size(),
                completedThisWeekCount,
                totalPatientsCount,
                averageRating,
                reviewCount,
                pendingLeaveRequestsCount,
                todayAppointments,
                diagnosisBreakdown,
                recentPatients,
                recentReviews
        );
    }

    public DoctorRatingsOverviewResponse getRatingsOverview(String email) {
        User doctor = getUserByEmail(email);
        Integer doctorId = doctor.getId();

        List<Rating> ratings = ratingRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId);
        long reviewCount = ratings.size();

        Double avgRatingRaw = ratingRepository.averageRatingByDoctorId(doctorId);
        BigDecimal averageRating = avgRatingRaw != null
                ? BigDecimal.valueOf(avgRatingRaw).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        long recommendCount = ratings.stream()
                .filter(r -> r.getRating() != null && r.getRating() >= 4)
                .count();
        double recommendPercentage = reviewCount > 0 ? percentage(recommendCount, reviewCount) : 0;

        List<DoctorReviewResponse> reviews = ratings.stream()
                .map(this::toDoctorReviewResponse)
                .toList();

        return new DoctorRatingsOverviewResponse(averageRating, reviewCount, recommendPercentage, reviews);
    }

    public List<ChartPointResponse> getAppointmentsChart(String email, String period) {
        User doctor = getUserByEmail(email);
        Integer doctorId = doctor.getId();
        LocalDate today = LocalDate.now();

        if ("month".equalsIgnoreCase(period)) {
            return buildMonthlyChart(doctorId, today);
        }
        return buildWeeklyChart(doctorId, today);
    }

    private List<ChartPointResponse> buildWeeklyChart(Integer doctorId, LocalDate today) {
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        List<Appointment> weekAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDateBetween(doctorId, weekStart, weekStart.plusDays(6)).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .toList();

        List<ChartPointResponse> points = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            long count = weekAppointments.stream()
                    .filter(a -> a.getAppointmentDate().equals(day))
                    .count();
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(new ChartPointResponse(label, count));
        }
        return points;
    }

    private List<ChartPointResponse> buildMonthlyChart(Integer doctorId, LocalDate today) {
        YearMonth yearMonth = YearMonth.from(today);
        LocalDate monthStart = yearMonth.atDay(1);
        LocalDate monthEnd = yearMonth.atEndOfMonth();
        List<Appointment> monthAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDateBetween(doctorId, monthStart, monthEnd).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .toList();

        int weeksInMonth = (yearMonth.lengthOfMonth() - 1) / 7 + 1;
        List<ChartPointResponse> points = new ArrayList<>();
        for (int week = 1; week <= weeksInMonth; week++) {
            int currentWeek = week;
            long count = monthAppointments.stream()
                    .filter(a -> weekOfMonth(a.getAppointmentDate()) == currentWeek)
                    .count();
            points.add(new ChartPointResponse("Week " + week, count));
        }
        return points;
    }

    private int weekOfMonth(LocalDate date) {
        return (date.getDayOfMonth() - 1) / 7 + 1;
    }

    private List<DiagnosisBreakdownItem> buildDiagnosisBreakdown(List<Diagnosis> diagnoses) {
        if (diagnoses.isEmpty()) {
            return List.of();
        }
        Map<String, Long> counts = new HashMap<>();
        for (Diagnosis diagnosis : diagnoses) {
            counts.merge(diagnosis.getName(), 1L, Long::sum);
        }
        List<Map.Entry<String, Long>> sorted = counts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .toList();

        long total = diagnoses.size();
        List<DiagnosisBreakdownItem> result = new ArrayList<>();
        long otherCount = 0;
        for (int i = 0; i < sorted.size(); i++) {
            if (i < DIAGNOSIS_BREAKDOWN_TOP_N) {
                Map.Entry<String, Long> entry = sorted.get(i);
                result.add(new DiagnosisBreakdownItem(entry.getKey(), entry.getValue(), percentage(entry.getValue(), total)));
            } else {
                otherCount += sorted.get(i).getValue();
            }
        }
        if (otherCount > 0) {
            result.add(new DiagnosisBreakdownItem("Other", otherCount, percentage(otherCount, total)));
        }
        return result;
    }

    private double percentage(long count, long total) {
        return Math.round((count * 1000.0) / total) / 10.0;
    }

    private List<DoctorRecentPatientResponse> buildRecentPatients(List<Appointment> appointments) {
        Map<Integer, Appointment> latestByPatient = new HashMap<>();
        for (Appointment appointment : appointments) {
            Integer patientId = appointment.getPatient().getId();
            Appointment existing = latestByPatient.get(patientId);
            if (existing == null || appointment.getAppointmentDate().isAfter(existing.getAppointmentDate())) {
                latestByPatient.put(patientId, appointment);
            }
        }
        return latestByPatient.values().stream()
                .sorted(Comparator.comparing(Appointment::getAppointmentDate).reversed())
                .limit(RECENT_PATIENTS_LIMIT)
                .map(a -> new DoctorRecentPatientResponse(
                        a.getPatient().getId(),
                        a.getPatient().getFirstName(),
                        a.getPatient().getLastName(),
                        a.getAppointmentDate()
                ))
                .toList();
    }

    private DoctorAppointmentResponse toDoctorAppointmentResponse(Appointment appointment) {
        User patient = appointment.getPatient();
        return new DoctorAppointmentResponse(
                appointment.getId(),
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getReason(),
                appointment.getStatus()
        );
    }

    private DoctorReviewResponse toDoctorReviewResponse(Rating rating) {
        User patient = rating.getPatient();
        return new DoctorReviewResponse(
                rating.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                rating.getRating(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }
}
