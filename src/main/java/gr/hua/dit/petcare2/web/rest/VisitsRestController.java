package gr.hua.dit.petcare2.web.rest;

import gr.hua.dit.petcare2.core.model.Visits;
import gr.hua.dit.petcare2.core.service.VisitsService;
import gr.hua.dit.petcare2.web.rest.dto.CreateVisitRequest;
import gr.hua.dit.petcare2.web.rest.dto.UpdateVisitStatusRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class VisitsRestController {

    private final VisitsService visitsService;

    public VisitsRestController(VisitsService visitsService) {
        this.visitsService = visitsService;
    }

    // GET /api/pets/{petId}/visits
    @GetMapping("/pets/{petId}/visits")
    public List<Visits> listForPet(@PathVariable Long petId) {
        return visitsService.getVisitsForPet(petId);
    }

    // POST /api/pets/{petId}/visits
    @PostMapping("/pets/{petId}/visits")
    @ResponseStatus(HttpStatus.CREATED)
    public Visits create(@PathVariable Long petId, @RequestBody CreateVisitRequest req) {
        LocalDateTime start = LocalDateTime.parse(req.startTime);
        return visitsService.createVisits(petId, req.vetId, start, req.description);
    }

    // PATCH /api/visits/{visitId}/status
    @PatchMapping("/visits/{visitId}/status")
    public Visits updateStatus(@PathVariable Long visitId, @RequestBody UpdateVisitStatusRequest req) {
        return visitsService.updateStatus(visitId, req.status);
    }

    // (BONUS αλλά πολύ χρήσιμο) GET /api/owners/{ownerId}/visits
    @GetMapping("/owners/{ownerId}/visits")
    public List<Visits> listForOwner(@PathVariable Long ownerId) {
        return visitsService.getVisitsForOwner(ownerId);
    }
}
