package rs.ac.bg.etf.medicalofficebackend.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import rs.ac.bg.etf.medicalofficebackend.exceptions.DuplicateFieldException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.EmailAlreadyInUseException;
import rs.ac.bg.etf.medicalofficebackend.exceptions.ResourceNotFoundException;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Appointment;
import rs.ac.bg.etf.medicalofficebackend.models.entities.DoctorProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctordayoff;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctoroffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctorschedule;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicaloffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalofficeholiday;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicalofficeworkinghour;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Notification;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Specialization;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Suspension;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddDoctorRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.AddOfficeRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.SpecializationRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.SuspendDoctorRequest;
import rs.ac.bg.etf.medicalofficebackend.models.requests.WorkingHourEntry;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminAppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminAppointmentStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDashboardResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDoctorResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDoctorStatRow;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminDoctorStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminHolidayResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminNonWorkingDayResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOccupancyResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeLocationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeStatRow;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminOfficeStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminPatientResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminPatientStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminRecentAppointmentResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminSpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminSpecializationStatResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminSuspensionResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AdminTopDoctorResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AgeGroupStat;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ChartPointResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.NotificationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.WorkingHourResponse;
import rs.ac.bg.etf.medicalofficebackend.repositories.AppointmentRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctordayoffRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorscheduleRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalofficeholidayRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalofficeworkinghourRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.NotificationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.PatientProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.RatingRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.SpecializationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.SuspensionRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class AdminService {

    private static final String DOCTOR = "DOCTOR";
    private static final String PATIENT = "PATIENT";
    private static final String CANCELLED = "CANCELLED";
    private static final String APPROVED = "APPROVED";
    private static final List<String> WEEK_DAYS = List.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"
    );

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalofficeRepository medicalofficeRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final SuspensionRepository suspensionRepository;
    private final RatingRepository ratingRepository;
    private final SpecializationRepository specializationRepository;
    private final DoctorofficeRepository doctorofficeRepository;
    private final DoctorscheduleRepository doctorscheduleRepository;
    private final DoctordayoffRepository doctordayoffRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final MedicalofficeworkinghourRepository medicalofficeworkinghourRepository;
    private final MedicalofficeholidayRepository medicalofficeholidayRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                         AppointmentRepository appointmentRepository,
                         MedicalofficeRepository medicalofficeRepository,
                         DoctorProfileRepository doctorProfileRepository,
                         SuspensionRepository suspensionRepository,
                         RatingRepository ratingRepository,
                         SpecializationRepository specializationRepository,
                         DoctorofficeRepository doctorofficeRepository,
                         DoctorscheduleRepository doctorscheduleRepository,
                         DoctordayoffRepository doctordayoffRepository,
                         PatientProfileRepository patientProfileRepository,
                         MedicalofficeworkinghourRepository medicalofficeworkinghourRepository,
                         MedicalofficeholidayRepository medicalofficeholidayRepository,
                         NotificationRepository notificationRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalofficeRepository = medicalofficeRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.suspensionRepository = suspensionRepository;
        this.ratingRepository = ratingRepository;
        this.specializationRepository = specializationRepository;
        this.doctorofficeRepository = doctorofficeRepository;
        this.doctorscheduleRepository = doctorscheduleRepository;
        this.doctordayoffRepository = doctordayoffRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.medicalofficeworkinghourRepository = medicalofficeworkinghourRepository;
        this.medicalofficeholidayRepository = medicalofficeholidayRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<NotificationResponse> getNotifications(String email) {
        User admin = getUserByEmail(email);
        return notificationRepository.findByAdminIdOrderByCreatedAtDesc(admin.getId()).stream()
                .map(this::toNotificationResponse)
                .toList();
    }

    public long getUnreadNotificationsCount(String email) {
        User admin = getUserByEmail(email);
        return notificationRepository.countByAdminIdAndIsReadFalse(admin.getId());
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
        User admin = getUserByEmail(email);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (notification.getAdmin() == null || !notification.getAdmin().getId().equals(admin.getId())) {
            throw new ResourceNotFoundException("Notification not found.");
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    public AdminDashboardResponse getDashboard() {
        return new AdminDashboardResponse(
                buildStats(),
                buildWeeklyChart(),
                buildTopDoctors(),
                buildSpecializationStats(),
                buildRecentAppointments()
        );
    }

    private AdminStatsResponse buildStats() {
        YearMonth thisMonth = YearMonth.now();
        YearMonth lastMonth = thisMonth.minusMonths(1);

        List<User> patients = userRepository.findByRoleOrderByFirstNameAscLastNameAsc(PATIENT);
        long patientsCount = patients.size();
        long patientsThisMonth = countInMonth(patients.stream().map(User::getCreatedAt), thisMonth);
        long patientsLastMonth = countInMonth(patients.stream().map(User::getCreatedAt), lastMonth);
        int patientsGrowthPercent = percentChange(patientsLastMonth, patientsThisMonth);

        List<User> doctors = userRepository.findByRoleOrderByFirstNameAscLastNameAsc(DOCTOR);
        long doctorsCount = doctors.size();
        long doctorsNewThisMonth = countInMonth(doctors.stream().map(User::getCreatedAt), thisMonth);

        List<Medicaloffice> offices = medicalofficeRepository.findAll();
        long officesCount = offices.size();
        long officesNewThisMonth = countInMonth(offices.stream().map(Medicaloffice::getCreatedAt), thisMonth);

        List<Appointment> appointments = appointmentRepository.findAll();
        long appointmentsCount = appointments.size();
        long appointmentsThisMonth = countInMonth(appointments.stream().map(Appointment::getCreatedAt), thisMonth);
        long appointmentsLastMonth = countInMonth(appointments.stream().map(Appointment::getCreatedAt), lastMonth);
        int appointmentsGrowthPercent = percentChange(appointmentsLastMonth, appointmentsThisMonth);

        long suspendedDoctorsCount = suspensionRepository.countActive(Instant.now());
        long suspendedDoctorsNewThisMonth = suspensionRepository
                .findByStartDateBetween(monthStartInstant(thisMonth), monthEndInstant(thisMonth))
                .size();

        return new AdminStatsResponse(
                patientsCount, patientsGrowthPercent,
                doctorsCount, doctorsNewThisMonth,
                officesCount, officesNewThisMonth,
                appointmentsCount, appointmentsGrowthPercent,
                suspendedDoctorsCount, suspendedDoctorsNewThisMonth
        );
    }

    private long countInMonth(Stream<Instant> createdAts, YearMonth month) {
        return createdAts
                .filter(instant -> instant != null && YearMonth.from(instant.atZone(ZoneId.systemDefault())).equals(month))
                .count();
    }

    private Instant monthStartInstant(YearMonth month) {
        return month.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    private Instant monthEndInstant(YearMonth month) {
        return month.atEndOfMonth().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    private int percentChange(long previous, long current) {
        if (previous == 0) {
            return current == 0 ? 0 : 100;
        }
        return (int) Math.round(((current - previous) / (double) previous) * 100);
    }

    private List<ChartPointResponse> buildWeeklyChart() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        List<Appointment> weekAppointments = appointmentRepository
                .findByAppointmentDateBetween(weekStart, weekStart.plusDays(6)).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .toList();

        List<ChartPointResponse> points = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            long count = weekAppointments.stream().filter(a -> a.getAppointmentDate().equals(day)).count();
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(new ChartPointResponse(label, count));
        }
        return points;
    }

    private List<AdminTopDoctorResponse> buildTopDoctors() {
        Map<DoctorProfile, Double> ratingsByProfile = new LinkedHashMap<>();
        for (DoctorProfile profile : doctorProfileRepository.findAll()) {
            Double averageRating = ratingRepository.averageRatingByDoctorId(profile.getId());
            if (averageRating != null) {
                ratingsByProfile.put(profile, averageRating);
            }
        }

        return ratingsByProfile.entrySet().stream()
                .sorted(Map.Entry.<DoctorProfile, Double>comparingByValue().reversed())
                .limit(4)
                .map(entry -> new AdminTopDoctorResponse(
                        entry.getKey().getId(),
                        entry.getKey().getUsers().getFirstName(),
                        entry.getKey().getUsers().getLastName(),
                        entry.getKey().getSpecialization().getName(),
                        entry.getValue()
                ))
                .toList();
    }

    private List<AdminSpecializationStatResponse> buildSpecializationStats() {
        List<Appointment> appointments = appointmentRepository.findAll();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (Appointment appointment : appointments) {
            DoctorProfile profile = doctorProfileRepository.findById(appointment.getDoctor().getId()).orElse(null);
            String specializationName = profile != null ? profile.getSpecialization().getName() : "Unknown";
            counts.merge(specializationName, 1L, Long::sum);
        }

        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(5)
                .map(entry -> new AdminSpecializationStatResponse(
                        entry.getKey(),
                        entry.getValue(),
                        max == 0 ? 0 : (int) Math.round((entry.getValue() * 100.0) / max)
                ))
                .toList();
    }

    private List<AdminRecentAppointmentResponse> buildRecentAppointments() {
        return appointmentRepository.findAll().stream()
                .sorted(Comparator.comparing(Appointment::getCreatedAt).reversed())
                .limit(5)
                .map(appointment -> {
                    DoctorProfile profile = doctorProfileRepository.findById(appointment.getDoctor().getId()).orElse(null);
                    String specializationName = profile != null ? profile.getSpecialization().getName() : "";
                    return new AdminRecentAppointmentResponse(
                            appointment.getId(),
                            appointment.getPatient().getFirstName(),
                            appointment.getPatient().getLastName(),
                            appointment.getDoctor().getFirstName(),
                            appointment.getDoctor().getLastName(),
                            specializationName,
                            appointment.getAppointmentDate(),
                            appointment.getStartTime(),
                            appointment.getStatus()
                    );
                })
                .toList();
    }

    public List<AdminDoctorResponse> getDoctors(String search) {
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;
        Instant now = Instant.now();

        return userRepository.findByRoleOrderByFirstNameAscLastNameAsc(DOCTOR).stream()
                .map(doctor -> toAdminDoctorResponse(doctor, now))
                .filter(response -> matchesDoctorSearch(response, normalizedSearch))
                .toList();
    }

    private AdminDoctorResponse toAdminDoctorResponse(User doctor, Instant now) {
        DoctorProfile profile = doctorProfileRepository.findById(doctor.getId()).orElse(null);
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctor.getId());
        boolean suspended = suspensionRepository.countActiveForDoctor(doctor.getId(), now) > 0;

        return new AdminDoctorResponse(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                profile != null ? profile.getSpecialization().getName() : "",
                doctor.getEmail(),
                doctor.getPhone(),
                doctoroffice != null ? doctoroffice.getMedicalOffice().getName() : "",
                suspended ? "SUSPENDED" : "ACTIVE"
        );
    }

    private boolean matchesDoctorSearch(AdminDoctorResponse doctor, String normalizedSearch) {
        if (normalizedSearch == null || normalizedSearch.isEmpty()) {
            return true;
        }
        String fullName = (doctor.firstName() + " " + doctor.lastName()).toLowerCase();
        String specialization = doctor.specializationName() != null ? doctor.specializationName().toLowerCase() : "";
        String email = doctor.email() != null ? doctor.email().toLowerCase() : "";
        String office = doctor.officeName() != null ? doctor.officeName().toLowerCase() : "";
        return fullName.contains(normalizedSearch)
                || specialization.contains(normalizedSearch)
                || email.contains(normalizedSearch)
                || office.contains(normalizedSearch);
    }

    @Transactional
    public AdminDoctorResponse addDoctor(AddDoctorRequest request) throws EmailAlreadyInUseException, DuplicateFieldException {
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new EmailAlreadyInUseException("An account with this email already exists");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateFieldException("This username is already taken");
        }

        Specialization specialization = specializationRepository.findById(request.getSpecializationId())
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found."));
        Medicaloffice medicalOffice = medicalofficeRepository.findById(request.getMedicalOfficeId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical office not found."));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(DOCTOR);
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        DoctorProfile profile = new DoctorProfile();
        profile.setUsers(user);
        profile.setSpecialization(specialization);
        profile.setBiography(request.getBiography());
        profile.setAverageRating(BigDecimal.ZERO);
        profile.setStatus("ACTIVE");
        if (request.getProfileImageBase64() != null && !request.getProfileImageBase64().isBlank()) {
            profile.setProfileImage(Base64.getDecoder().decode(request.getProfileImageBase64()));
        }
        doctorProfileRepository.save(profile);

        Doctoroffice doctoroffice = new Doctoroffice();
        doctoroffice.setDoctor(user);
        doctoroffice.setMedicalOffice(medicalOffice);
        doctorofficeRepository.save(doctoroffice);

        return toAdminDoctorResponse(user, Instant.now());
    }

    @Transactional
    public void suspendDoctor(String adminEmail, Integer doctorId, SuspendDoctorRequest request) {
        User admin = userRepository.findByEmail(adminEmail);
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found."));

        Suspension suspension = new Suspension();
        suspension.setDoctor(doctor);
        suspension.setAdmin(admin);
        suspension.setStartDate(request.getStartDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        suspension.setEndDate(request.getEndDate().atStartOfDay(ZoneId.systemDefault()).plusDays(1).toInstant());
        suspension.setReason(request.getReason());
        suspension.setCreatedAt(Instant.now());
        suspensionRepository.save(suspension);
    }

    @Transactional
    public void reinstateDoctor(Integer doctorId) {
        Instant now = Instant.now();
        List<Suspension> activeSuspensions = suspensionRepository.findActiveForDoctor(doctorId, now);
        for (Suspension suspension : activeSuspensions) {
            suspension.setEndDate(now);
            suspensionRepository.save(suspension);
        }
    }

    public List<AdminSuspensionResponse> getSuspensions() {
        Instant now = Instant.now();
        return suspensionRepository.findAllByOrderByStartDateDesc().stream()
                .map(suspension -> new AdminSuspensionResponse(
                        suspension.getId(),
                        suspension.getDoctor().getId(),
                        suspension.getDoctor().getFirstName(),
                        suspension.getDoctor().getLastName(),
                        suspension.getReason(),
                        suspension.getStartDate(),
                        suspension.getEndDate(),
                        (!now.isBefore(suspension.getStartDate()) && now.isBefore(suspension.getEndDate())) ? "Active" : "Expired"
                ))
                .toList();
    }

    public List<AdminNonWorkingDayResponse> getNonWorkingDays() {
        return doctordayoffRepository.findByStatusOrderByDateFromDesc(APPROVED).stream()
                .map(dayoff -> new AdminNonWorkingDayResponse(
                        dayoff.getId(),
                        dayoff.getDoctor().getFirstName(),
                        dayoff.getDoctor().getLastName(),
                        dayoff.getDateFrom(),
                        dayoff.getDateTo(),
                        dayoff.getReason(),
                        dayoff.getStatus()
                ))
                .toList();
    }

    public List<WorkingHourResponse> getDoctorWorkingHours(Integer doctorId) {
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctorId);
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

    public List<AdminPatientResponse> getPatients(String search) {
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;

        return userRepository.findByRoleOrderByFirstNameAscLastNameAsc(PATIENT).stream()
                .filter(patient -> matchesPatientSearch(patient, normalizedSearch))
                .map(patient -> {
                    var profile = patientProfileRepository.findById(patient.getId()).orElse(null);
                    return new AdminPatientResponse(
                            patient.getId(),
                            patient.getFirstName(),
                            patient.getLastName(),
                            patient.getEmail(),
                            patient.getPhone(),
                            profile != null ? profile.getDateOfBirth() : null,
                            patient.getCreatedAt()
                    );
                })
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

    public List<AdminOfficeResponse> getOffices(String search) {
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;

        return medicalofficeRepository.findAll().stream()
                .filter(office -> matchesOfficeSearch(office, normalizedSearch))
                .map(office -> new AdminOfficeResponse(
                        office.getId(),
                        office.getName(),
                        office.getAddress(),
                        office.getCity(),
                        office.getPhone(),
                        doctorofficeRepository.countByMedicalOfficeId(office.getId())
                ))
                .toList();
    }

    private boolean matchesOfficeSearch(Medicaloffice office, String normalizedSearch) {
        if (normalizedSearch == null || normalizedSearch.isEmpty()) {
            return true;
        }
        String name = office.getName() != null ? office.getName().toLowerCase() : "";
        String address = office.getAddress() != null ? office.getAddress().toLowerCase() : "";
        String city = office.getCity() != null ? office.getCity().toLowerCase() : "";
        return name.contains(normalizedSearch) || address.contains(normalizedSearch) || city.contains(normalizedSearch);
    }

    @Transactional
    public AdminOfficeResponse addOffice(AddOfficeRequest request) {
        Medicaloffice office = new Medicaloffice();
        office.setName(request.getName());
        office.setAddress(request.getAddress());
        office.setCity(request.getCity());
        office.setPhone(request.getPhone());
        office.setDescription(request.getDescription());
        office.setActive(true);
        office.setCreatedAt(Instant.now());

        double[] coordinates = geocodeAddress(request.getAddress(), request.getCity());
        if (coordinates != null) {
            office.setLatitude(BigDecimal.valueOf(coordinates[0]));
            office.setLongitude(BigDecimal.valueOf(coordinates[1]));
        }

        office = medicalofficeRepository.save(office);

        return new AdminOfficeResponse(office.getId(), office.getName(), office.getAddress(),
                office.getCity(), office.getPhone(), 0);
    }

    private double[] geocodeAddress(String address, String city) {
        try {
            String query = URLEncoder.encode(address + ", " + city, StandardCharsets.UTF_8);
            String url = "https://nominatim.openstreetmap.org/search?format=json&limit=1&q=" + query;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "MedicalOfficeApp/1.0")
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }

            JsonNode results = new ObjectMapper().readTree(response.body());
            if (!results.isArray() || results.isEmpty()) {
                return null;
            }

            JsonNode first = results.get(0);
            double lat = Double.parseDouble(first.get("lat").asText());
            double lon = Double.parseDouble(first.get("lon").asText());
            return new double[]{lat, lon};
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public void deleteOffice(Integer officeId) {
        if (!medicalofficeRepository.existsById(officeId)) {
            throw new ResourceNotFoundException("Medical office not found.");
        }
        medicalofficeRepository.deleteById(officeId);
    }

    public List<AdminOfficeLocationResponse> getOfficeLocations() {
        return medicalofficeRepository.findAll().stream()
                .map(office -> new AdminOfficeLocationResponse(
                        office.getId(),
                        office.getName(),
                        office.getAddress(),
                        office.getCity(),
                        office.getLatitude(),
                        office.getLongitude()
                ))
                .toList();
    }

    public List<WorkingHourResponse> getOfficeWorkingHours(Integer officeId) {
        Map<String, Medicalofficeworkinghour> byDay = medicalofficeworkinghourRepository
                .findByMedicalOfficeId(officeId).stream()
                .collect(java.util.stream.Collectors.toMap(Medicalofficeworkinghour::getDayOfWeek, h -> h));

        return WEEK_DAYS.stream()
                .map(day -> {
                    Medicalofficeworkinghour hour = byDay.get(day);
                    return new WorkingHourResponse(
                            day,
                            hour != null ? hour.getTimeFrom() : null,
                            hour != null ? hour.getTimeTo() : null
                    );
                })
                .toList();
    }

    @Transactional
    public List<WorkingHourResponse> updateOfficeWorkingHours(Integer officeId, List<WorkingHourEntry> entries) {
        Medicaloffice office = medicalofficeRepository.findById(officeId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical office not found."));

        Map<String, Medicalofficeworkinghour> byDay = medicalofficeworkinghourRepository
                .findByMedicalOfficeId(officeId).stream()
                .collect(java.util.stream.Collectors.toMap(Medicalofficeworkinghour::getDayOfWeek, h -> h));

        for (WorkingHourEntry entry : entries) {
            if (!WEEK_DAYS.contains(entry.getDayOfWeek())) {
                continue;
            }
            Medicalofficeworkinghour existing = byDay.get(entry.getDayOfWeek());
            boolean hasHours = entry.getTimeFrom() != null && entry.getTimeTo() != null;
            if (hasHours) {
                Medicalofficeworkinghour hour = existing != null ? existing : new Medicalofficeworkinghour();
                hour.setMedicalOffice(office);
                hour.setDayOfWeek(entry.getDayOfWeek());
                hour.setTimeFrom(entry.getTimeFrom());
                hour.setTimeTo(entry.getTimeTo());
                medicalofficeworkinghourRepository.save(hour);
            } else if (existing != null) {
                medicalofficeworkinghourRepository.delete(existing);
            }
        }

        return getOfficeWorkingHours(officeId);
    }

    public List<AdminHolidayResponse> getHolidays() {
        return medicalofficeholidayRepository.findAllByOrderByHolidayDateAsc().stream()
                .map(holiday -> new AdminHolidayResponse(
                        holiday.getId(),
                        holiday.getHolidayDate(),
                        holiday.getReason(),
                        holiday.getMedicalOffice().getName()
                ))
                .toList();
    }

    public List<AdminAppointmentResponse> getAppointments(String search) {
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;

        return appointmentRepository.findAll().stream()
                .filter(a -> matchesAppointmentSearch(a, normalizedSearch))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate).reversed()
                        .thenComparing(Comparator.comparing(Appointment::getStartTime).reversed()))
                .map(this::toAdminAppointmentResponse)
                .toList();
    }

    private boolean matchesAppointmentSearch(Appointment appointment, String normalizedSearch) {
        if (normalizedSearch == null || normalizedSearch.isEmpty()) {
            return true;
        }
        String patientName = (appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName()).toLowerCase();
        String doctorName = (appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName()).toLowerCase();
        String officeName = appointment.getMedicalOffice().getName().toLowerCase();
        String status = appointment.getStatus().toLowerCase();
        return patientName.contains(normalizedSearch)
                || doctorName.contains(normalizedSearch)
                || officeName.contains(normalizedSearch)
                || status.contains(normalizedSearch);
    }

    private AdminAppointmentResponse toAdminAppointmentResponse(Appointment appointment) {
        return new AdminAppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getFirstName(),
                appointment.getPatient().getLastName(),
                appointment.getDoctor().getFirstName(),
                appointment.getDoctor().getLastName(),
                appointment.getMedicalOffice().getName(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getStatus()
        );
    }

    public List<AdminAppointmentResponse> getCalendar(String period) {
        LocalDate today = LocalDate.now();
        LocalDate rangeStart;
        LocalDate rangeEnd;

        if ("month".equalsIgnoreCase(period)) {
            YearMonth yearMonth = YearMonth.from(today);
            rangeStart = yearMonth.atDay(1);
            rangeEnd = yearMonth.atEndOfMonth();
        } else {
            rangeStart = today.with(DayOfWeek.MONDAY);
            rangeEnd = rangeStart.plusDays(6);
        }

        return appointmentRepository.findByAppointmentDateBetween(rangeStart, rangeEnd).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getStartTime))
                .map(this::toAdminAppointmentResponse)
                .toList();
    }

    public List<AdminOccupancyResponse> getOfficeOccupancy(String period) {
        LocalDate today = LocalDate.now();
        LocalDate rangeStart;
        LocalDate rangeEnd;

        if ("month".equalsIgnoreCase(period)) {
            YearMonth yearMonth = YearMonth.from(today);
            rangeStart = yearMonth.atDay(1);
            rangeEnd = yearMonth.atEndOfMonth();
        } else {
            rangeStart = today.with(DayOfWeek.MONDAY);
            rangeEnd = rangeStart.plusDays(6);
        }

        double weeksInRange = (java.time.temporal.ChronoUnit.DAYS.between(rangeStart, rangeEnd) + 1) / 7.0;

        List<Appointment> rangeAppointments = appointmentRepository
                .findByAppointmentDateBetween(rangeStart, rangeEnd).stream()
                .filter(a -> !CANCELLED.equals(a.getStatus()))
                .toList();

        return medicalofficeRepository.findAll().stream()
                .map(office -> {
                    long bookedCount = rangeAppointments.stream()
                            .filter(a -> a.getMedicalOffice().getId().equals(office.getId()))
                            .count();

                    long weeklyMinutes = medicalofficeworkinghourRepository.findByMedicalOfficeId(office.getId()).stream()
                            .mapToLong(h -> java.time.Duration.between(h.getTimeFrom(), h.getTimeTo()).toMinutes())
                            .sum();
                    long totalSlots = Math.round((weeklyMinutes / 30.0) * weeksInRange);

                    int percentage = totalSlots == 0 ? 0 : (int) Math.min(100, Math.round((bookedCount * 100.0) / totalSlots));

                    return new AdminOccupancyResponse(office.getId(), office.getName(), percentage);
                })
                .sorted(Comparator.comparing(AdminOccupancyResponse::percentage).reversed())
                .toList();
    }

    public List<AdminSpecializationResponse> getSpecializations() {
        return specializationRepository.findAll().stream()
                .map(spec -> new AdminSpecializationResponse(
                        spec.getId(),
                        spec.getName(),
                        spec.getDescription(),
                        doctorProfileRepository.findAll().stream()
                                .filter(p -> p.getSpecialization().getId().equals(spec.getId()))
                                .count()
                ))
                .toList();
    }

    @Transactional
    public AdminSpecializationResponse addSpecialization(SpecializationRequest request) {
        Specialization specialization = new Specialization();
        specialization.setName(request.getName());
        specialization.setDescription(request.getDescription());
        specialization = specializationRepository.save(specialization);
        return new AdminSpecializationResponse(specialization.getId(), specialization.getName(),
                specialization.getDescription(), 0);
    }

    @Transactional
    public AdminSpecializationResponse updateSpecialization(Integer id, SpecializationRequest request) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found."));
        specialization.setName(request.getName());
        specialization.setDescription(request.getDescription());
        specialization = specializationRepository.save(specialization);
        Integer specializationId = specialization.getId();
        long doctorCount = doctorProfileRepository.findAll().stream()
                .filter(p -> p.getSpecialization().getId().equals(specializationId))
                .count();
        return new AdminSpecializationResponse(specialization.getId(), specialization.getName(),
                specialization.getDescription(), doctorCount);
    }

    @Transactional
    public void deleteSpecialization(Integer id) {
        if (!specializationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Specialization not found.");
        }
        specializationRepository.deleteById(id);
    }

    public AdminDoctorStatsResponse getDoctorStats() {
        List<User> doctors = userRepository.findByRoleOrderByFirstNameAscLastNameAsc(DOCTOR);
        long totalDoctors = doctors.size();

        List<Appointment> allAppointments = appointmentRepository.findAll();

        double averageRating = doctors.stream()
                .map(d -> ratingRepository.averageRatingByDoctorId(d.getId()))
                .filter(java.util.Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        YearMonth thisMonth = YearMonth.now();
        long appointmentsThisMonth = allAppointments.stream()
                .filter(a -> YearMonth.from(a.getAppointmentDate()).equals(thisMonth))
                .count();
        double avgAppointmentsPerDay = appointmentsThisMonth / (double) thisMonth.lengthOfMonth();

        List<AdminDoctorStatRow> topDoctors = doctors.stream()
                .map(doctor -> {
                    long appointmentCount = allAppointments.stream()
                            .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
                            .count();
                    DoctorProfile profile = doctorProfileRepository.findById(doctor.getId()).orElse(null);
                    Double rating = ratingRepository.averageRatingByDoctorId(doctor.getId());
                    return new AdminDoctorStatRow(
                            doctor.getFirstName(),
                            doctor.getLastName(),
                            profile != null ? profile.getSpecialization().getName() : "",
                            appointmentCount,
                            rating != null ? rating : 0.0
                    );
                })
                .sorted(Comparator.comparingLong(AdminDoctorStatRow::appointmentCount).reversed())
                .limit(5)
                .toList();

        return new AdminDoctorStatsResponse(totalDoctors, averageRating, avgAppointmentsPerDay, topDoctors);
    }

    public AdminPatientStatsResponse getPatientStats() {
        List<User> patients = userRepository.findByRoleOrderByFirstNameAscLastNameAsc(PATIENT);
        long totalPatients = patients.size();

        YearMonth thisMonth = YearMonth.now();
        long newThisMonth = patients.stream()
                .filter(p -> p.getCreatedAt() != null
                        && YearMonth.from(p.getCreatedAt().atZone(ZoneId.systemDefault())).equals(thisMonth))
                .count();

        Map<String, Long> ageBuckets = new LinkedHashMap<>();
        ageBuckets.put("0-18", 0L);
        ageBuckets.put("19-35", 0L);
        ageBuckets.put("36-55", 0L);
        ageBuckets.put("56+", 0L);

        LocalDate today = LocalDate.now();
        long withBirthDate = 0;
        for (User patient : patients) {
            var profile = patientProfileRepository.findById(patient.getId()).orElse(null);
            if (profile == null || profile.getDateOfBirth() == null) {
                continue;
            }
            withBirthDate++;
            int age = Period.between(profile.getDateOfBirth(), today).getYears();
            if (age <= 18) {
                ageBuckets.merge("0-18", 1L, Long::sum);
            } else if (age <= 35) {
                ageBuckets.merge("19-35", 1L, Long::sum);
            } else if (age <= 55) {
                ageBuckets.merge("36-55", 1L, Long::sum);
            } else {
                ageBuckets.merge("56+", 1L, Long::sum);
            }
        }

        long finalWithBirthDate = withBirthDate;
        List<AgeGroupStat> ageGroups = ageBuckets.entrySet().stream()
                .map(e -> new AgeGroupStat(e.getKey(),
                        finalWithBirthDate == 0 ? 0 : (int) Math.round((e.getValue() * 100.0) / finalWithBirthDate)))
                .toList();

        return new AdminPatientStatsResponse(totalPatients, newThisMonth, ageGroups);
    }

    public AdminOfficeStatsResponse getOfficeStats() {
        List<Medicaloffice> offices = medicalofficeRepository.findAll();
        long totalOffices = offices.size();

        List<Appointment> allAppointments = appointmentRepository.findAll();
        YearMonth thisMonth = YearMonth.now();
        long appointmentsThisMonth = allAppointments.stream()
                .filter(a -> YearMonth.from(a.getAppointmentDate()).equals(thisMonth))
                .count();

        List<AdminOfficeStatRow> rows = offices.stream()
                .map(office -> {
                    long doctorCount = doctorofficeRepository.countByMedicalOfficeId(office.getId());
                    long appointmentCount = allAppointments.stream()
                            .filter(a -> a.getMedicalOffice().getId().equals(office.getId()))
                            .count();
                    return new AdminOfficeStatRow(office.getName(), office.getCity(), doctorCount, appointmentCount);
                })
                .sorted(Comparator.comparingLong(AdminOfficeStatRow::appointmentCount).reversed())
                .toList();

        return new AdminOfficeStatsResponse(totalOffices, appointmentsThisMonth, rows);
    }

    public AdminAppointmentStatsResponse getAppointmentStats() {
        List<Appointment> allAppointments = appointmentRepository.findAll();
        YearMonth thisMonth = YearMonth.now();
        List<Appointment> thisMonthAppointments = allAppointments.stream()
                .filter(a -> YearMonth.from(a.getAppointmentDate()).equals(thisMonth))
                .toList();

        Map<String, Long> statusCounts = new HashMap<>();
        for (Appointment appointment : thisMonthAppointments) {
            statusCounts.merge(appointment.getStatus(), 1L, Long::sum);
        }

        List<AdminAppointmentResponse> recent = allAppointments.stream()
                .sorted(Comparator.comparing(Appointment::getCreatedAt).reversed())
                .limit(5)
                .map(this::toAdminAppointmentResponse)
                .toList();

        return new AdminAppointmentStatsResponse(thisMonthAppointments.size(), statusCounts, recent);
    }
}
