package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.VisitStatus;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.service.VisitsService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/ui/vets/{vetId}/visits")
public class VetVisitsUiController {

    private final VisitsService visitsService;
    private final PersonRepository personRepository;

    public VetVisitsUiController(VisitsService visitsService, PersonRepository personRepository) {
        this.visitsService = visitsService;
        this.personRepository = personRepository;
    }

    private Person requireLoggedVet(Authentication auth, Long vetId) {
        Person logged = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (logged.getPersonType() != PersonType.VET) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a VET");
        }

        // το getId() σου επιστρέφει primitive long -> σύγκριση με !=
        if (logged.getId() != vetId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own visits");
        }
        return logged;
    }

    @GetMapping
    public String myVisits(@PathVariable Long vetId, Authentication auth, Model model) {
        Person vet = requireLoggedVet(auth, vetId);

        model.addAttribute("vet", vet);
        model.addAttribute("visits", visitsService.getVisitsForVet(vetId));
        model.addAttribute("allStatuses", VisitStatus.values());

        return "vet-visits"; // templates/vet-visits.html
    }

    @PostMapping("/{visitId}/status")
    public String changeStatus(@PathVariable Long vetId,
                               @PathVariable Long visitId,
                               @RequestParam("status") VisitStatus status,
                               Authentication auth) {

        requireLoggedVet(auth, vetId);

        // ΜΟΝΟ ο ίδιος vet για ΔΙΚΟ του visit (service-level check)
        visitsService.updateStatusAsVet(auth.getName(), visitId, status);

        return "redirect:/ui/vets/" + vetId + "/visits";
    }

    @GetMapping("/today")
    public String myVisitsToday(@PathVariable Long vetId, Authentication auth, Model model) {
        Person vet = requireLoggedVet(auth, vetId);

        model.addAttribute("vet", vet);
        model.addAttribute("visits", visitsService.getTodayVisitsForVet(vetId));
        model.addAttribute("allStatuses", VisitStatus.values());

        return "vet-visits";
    }

}
