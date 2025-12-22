package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Visits;
import gr.hua.dit.petcare2.core.service.VisitsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/visits")
public class VisitsController {

    private final VisitsService visitsService;

    public VisitsController(VisitsService visitsService) {
        this.visitsService = visitsService;
    }

    @PostMapping
    public ResponseEntity<Visits> createVisit(@RequestBody @Valid CreateVisitRequest request) {

        Visits visit = visitsService.createVisits(
                request.getPetId(),
                request.getVetId(),
                request.getStartTime(),
                request.getDescription()
        );

        return ResponseEntity.ok(visit);

    }

    // ------------------------------
    // Ιστορικό επισκέψεων για pet
    // ------------------------------
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<Visits>> getVisitsForPet(@PathVariable("petId") Long petId) {
        List<Visits> visits = visitsService.getVisitsForPet(petId);
        return ResponseEntity.ok(visits);
    }

    // ------------------------------
    // Ιστορικό επισκέψεων για owner
    // ------------------------------
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Visits>> getVisitsForOwner(@PathVariable("ownerId") Long ownerId) {
        List<Visits> visits = visitsService.getVisitsForOwner(ownerId);
        return ResponseEntity.ok(visits);
    }

    public static class CreateVisitRequest {

        @NotNull
        private Long petId;

        @NotNull
        private Long vetId;

        @NotNull
        private LocalDateTime startTime;

        @NotBlank
        private String description;

        public Long getPetId() {
            return petId;
        }

        public void setPetId(Long petId) {
            this.petId = petId;
        }

        public Long getVetId() {
            return vetId;
        }

        public void setVetId(Long vetId) {
            this.vetId = vetId;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}