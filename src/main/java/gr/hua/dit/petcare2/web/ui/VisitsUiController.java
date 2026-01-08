package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.model.VisitStatus;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.service.VisitsService;
import gr.hua.dit.petcare2.web.ui.dto.VisitForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/ui/pets/{petId}/visits")
public class VisitsUiController {

    private final VisitsService visitsService;
    private final PetRepository petRepository;
    private final PersonRepository personRepository;

    public VisitsUiController(VisitsService visitsService, PetRepository petRepository, PersonRepository personRepository) {
        this.visitsService = visitsService;
        this.petRepository = petRepository;
        this.personRepository = personRepository;
    }

    @GetMapping
    public String page(@PathVariable Long petId, Model model) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        model.addAttribute("pet", pet);
        model.addAttribute("visits", visitsService.getVisitsForPet(petId));
        model.addAttribute("vets", personRepository.findByPersonType(PersonType.VET));
        model.addAttribute("visitForm", new VisitForm());
        model.addAttribute("allStatuses", VisitStatus.values());

        return "pet-visits";
    }

    @PostMapping
    public String create(@PathVariable Long petId, @ModelAttribute("visitForm") VisitForm form) {
        LocalDateTime start = LocalDateTime.parse(form.getStartTime()); // format: 2026-01-08T14:30
        visitsService.createVisits(petId, form.getVetId(), start, form.getDescription());
        return "redirect:/ui/pets/" + petId + "/visits";
    }

    // Προαιρετικό: αλλαγή status από UI
    @PostMapping("/status/{visitId}")
    public String changeStatus(@PathVariable Long petId,
                               @PathVariable Long visitId,
                               @RequestParam("status") VisitStatus status) {
        visitsService.updateStatus(visitId, status);
        return "redirect:/ui/pets/" + petId + "/visits";
    }
}