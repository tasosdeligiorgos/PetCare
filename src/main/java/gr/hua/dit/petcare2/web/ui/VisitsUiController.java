package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.model.VisitStatus;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.service.VisitsService;
import gr.hua.dit.petcare2.web.ui.dto.VisitForm;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/ui/pets/{petId}/visits")
public class VisitsUiController {

    private final VisitsService visitsService;
    private final PetRepository petRepository;
    private final PersonRepository personRepository;

    public VisitsUiController(VisitsService visitsService,
                              PetRepository petRepository,
                              PersonRepository personRepository) {
        this.visitsService = visitsService;
        this.petRepository = petRepository;
        this.personRepository = personRepository;
    }

    private Person requireLoggedOwner(Authentication auth) {
        Person owner = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (owner.getPersonType() != PersonType.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an OWNER");
        }
        return owner;
    }

    private Pet requirePetOfOwner(Long petId, Person owner) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));

        // το getId() σου είναι primitive long -> σύγκριση με !=
        if (pet.getOwner() == null || pet.getOwner().getId() != owner.getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your pet");
        }
        return pet;
    }

    @GetMapping
    public String page(@PathVariable Long petId, Authentication auth, Model model) {
        Person owner = requireLoggedOwner(auth);
        Pet pet = requirePetOfOwner(petId, owner);

        model.addAttribute("pet", pet);
        model.addAttribute("visits", visitsService.getVisitsForPet(petId));
        model.addAttribute("vets", personRepository.findByPersonType(PersonType.VET));
        model.addAttribute("visitForm", new VisitForm());

        return "pet-visits";
    }

    @PostMapping
    public String create(@PathVariable Long petId,
                         @ModelAttribute("visitForm") VisitForm form) {

        LocalDateTime start = LocalDateTime.parse(form.getStartTime());

        try {
            visitsService.createVisits(petId, form.getVetId(), start, form.getDescription());
            return "redirect:/ui/pets/" + petId + "/visits?booked";
        } catch (IllegalStateException ex) {

            String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();

            if (msg.contains("past")) {
                return "redirect:/ui/pets/" + petId + "/visits?past";
            }

            return "redirect:/ui/pets/" + petId + "/visits?slotTaken";
        }
    }
    @PostMapping("/{visitId}/status")
    public String changeStatus(@PathVariable Long vetId,
                               @PathVariable Long visitId,
                               @RequestParam("status") VisitStatus status,
                               Authentication auth) {

        visitsService.updateStatusAsVet(auth.getName(), visitId, status);
        return "redirect:/ui/vets/" + vetId + "/visits";
    }


}
