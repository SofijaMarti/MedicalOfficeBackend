package rs.ac.bg.etf.medicalofficebackend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.etf.medicalofficebackend.models.responses.AboutStatsResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ClinicResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicDoctorResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicReviewResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.PublicSpecializationResponse;
import rs.ac.bg.etf.medicalofficebackend.models.responses.ReviewsSummaryResponse;
import rs.ac.bg.etf.medicalofficebackend.services.PublicService;

import java.util.List;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final PublicService publicService;

    public PublicController(PublicService publicService) {
        this.publicService = publicService;
    }

    @GetMapping("/clinics")
    public ResponseEntity<List<ClinicResponse>> getClinics() {
        return ResponseEntity.ok(publicService.getClinics());
    }

    @GetMapping("/specializations")
    public ResponseEntity<List<PublicSpecializationResponse>> getSpecializations() {
        return ResponseEntity.ok(publicService.getSpecializations());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<PublicDoctorResponse>> getDoctors(
            @RequestParam(required = false) Integer specializationId,
            @RequestParam(required = false) Integer officeId,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(publicService.getDoctors(specializationId, officeId, search));
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<PublicReviewResponse>> getReviews() {
        return ResponseEntity.ok(publicService.getReviews());
    }

    @GetMapping("/reviews/summary")
    public ResponseEntity<ReviewsSummaryResponse> getReviewsSummary() {
        return ResponseEntity.ok(publicService.getReviewsSummary());
    }

    @GetMapping("/about-stats")
    public ResponseEntity<AboutStatsResponse> getAboutStats() {
        return ResponseEntity.ok(publicService.getAboutStats());
    }
}
