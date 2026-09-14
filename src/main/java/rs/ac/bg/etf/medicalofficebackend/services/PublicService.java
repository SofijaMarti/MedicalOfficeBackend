package rs.ac.bg.etf.medicalofficebackend.services;

import org.springframework.stereotype.Service;
import rs.ac.bg.etf.medicalofficebackend.models.entities.DoctorProfile;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Doctoroffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Medicaloffice;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Rating;
import rs.ac.bg.etf.medicalofficebackend.models.entities.Specialization;
import rs.ac.bg.etf.medicalofficebackend.models.entities.User;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AboutStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ClinicResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicDoctorResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicReviewResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicSpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ReviewsSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorProfileRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.DoctorofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.MedicalofficeRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.RatingRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.SpecializationRepository;
import rs.ac.bg.etf.medicalofficebackend.repositories.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PublicService {

    private static final String ACTIVE = "ACTIVE";
    private static final String DOCTOR_ROLE = "DOCTOR";
    private static final String PATIENT_ROLE = "PATIENT";
    private static final int REVIEWS_LIMIT = 20;

    private final MedicalofficeRepository medicalofficeRepository;
    private final SpecializationRepository specializationRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorofficeRepository doctorofficeRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public PublicService(MedicalofficeRepository medicalofficeRepository, SpecializationRepository specializationRepository,
                          DoctorProfileRepository doctorProfileRepository, DoctorofficeRepository doctorofficeRepository,
                          RatingRepository ratingRepository, UserRepository userRepository) {
        this.medicalofficeRepository = medicalofficeRepository;
        this.specializationRepository = specializationRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.doctorofficeRepository = doctorofficeRepository;
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
    }

    public List<ClinicResponse> getClinics() {
        return medicalofficeRepository.findAll().stream()
                .filter(Medicaloffice::getActive)
                .map(office -> new ClinicResponse(
                        office.getId(),
                        office.getName(),
                        office.getAddress(),
                        office.getCity(),
                        office.getPhone(),
                        office.getDescription(),
                        office.getImage(),
                        office.getLatitude(),
                        office.getLongitude()
                ))
                .toList();
    }

    public List<PublicSpecializationResponse> getSpecializations() {
        List<DoctorProfile> activeDoctorProfiles = doctorProfileRepository.findAll().stream()
                .filter(dp -> ACTIVE.equals(dp.getStatus()))
                .toList();
        return specializationRepository.findAll().stream()
                .map(specialization -> {
                    long doctorCount = activeDoctorProfiles.stream()
                            .filter(dp -> specialization.getId().equals(dp.getSpecialization().getId()))
                            .count();
                    return new PublicSpecializationResponse(
                            specialization.getId(),
                            specialization.getName(),
                            specialization.getDescription(),
                            doctorCount
                    );
                })
                .toList();
    }

    public List<PublicDoctorResponse> getDoctors(Integer specializationId, Integer officeId, String search) {
        String normalizedSearch = search != null ? search.trim().toLowerCase() : null;
        return doctorProfileRepository.findAll().stream()
                .filter(dp -> ACTIVE.equals(dp.getStatus()))
                .filter(dp -> specializationId == null || specializationId.equals(dp.getSpecialization().getId()))
                .filter(dp -> officeId == null || matchesOffice(dp, officeId))
                .filter(dp -> matchesSearch(dp, normalizedSearch))
                .map(this::toPublicDoctorResponse)
                .toList();
    }

    private boolean matchesOffice(DoctorProfile doctorProfile, Integer officeId) {
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctorProfile.getUsers().getId());
        return doctoroffice != null && officeId.equals(doctoroffice.getMedicalOffice().getId());
    }

    private boolean matchesSearch(DoctorProfile doctorProfile, String normalizedSearch) {
        if (normalizedSearch == null || normalizedSearch.isEmpty()) {
            return true;
        }
        User doctorUser = doctorProfile.getUsers();
        String fullName = (doctorUser.getFirstName() + " " + doctorUser.getLastName()).toLowerCase();
        return fullName.contains(normalizedSearch);
    }

    private PublicDoctorResponse toPublicDoctorResponse(DoctorProfile doctorProfile) {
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
        return new PublicDoctorResponse(
                doctorUser.getId(),
                doctorUser.getFirstName(),
                doctorUser.getLastName(),
                specialization.getId(),
                specialization.getName(),
                doctorProfile.getBiography(),
                averageRating,
                reviewCount,
                officeName,
                officeAddress,
                officeCity
        );
    }

    public List<PublicReviewResponse> getReviews() {
        return ratingRepository.findAllByOrderByCreatedAtDesc().stream()
                .limit(REVIEWS_LIMIT)
                .map(this::toPublicReviewResponse)
                .toList();
    }

    private PublicReviewResponse toPublicReviewResponse(Rating rating) {
        User patient = rating.getPatient();
        User doctor = rating.getDoctor();
        Doctoroffice doctoroffice = doctorofficeRepository.findFirstByDoctorId(doctor.getId());
        String officeName = doctoroffice != null ? doctoroffice.getMedicalOffice().getName() : null;
        return new PublicReviewResponse(
                rating.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                doctor.getFirstName(),
                doctor.getLastName(),
                officeName,
                rating.getRating(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }

    public ReviewsSummaryResponse getReviewsSummary() {
        Double avgRating = ratingRepository.averageRatingOverall();
        BigDecimal averageRating = avgRating != null
                ? BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new ReviewsSummaryResponse(averageRating, ratingRepository.count());
    }

    public AboutStatsResponse getAboutStats() {
        long clinicsCount = medicalofficeRepository.findAll().stream()
                .filter(Medicaloffice::getActive)
                .count();
        long doctorsCount = userRepository.countByRole(DOCTOR_ROLE);
        long patientsCount = userRepository.countByRole(PATIENT_ROLE);
        Double avgRating = ratingRepository.averageRatingOverall();
        BigDecimal averageRating = avgRating != null
                ? BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new AboutStatsResponse(clinicsCount, doctorsCount, patientsCount, averageRating);
    }
}
