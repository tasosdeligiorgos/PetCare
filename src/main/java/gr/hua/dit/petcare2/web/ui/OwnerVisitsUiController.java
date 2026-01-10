package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.service.VisitsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ui/owners/{ownerId}/visits")
public class OwnerVisitsUiController {

    private final VisitsService visitsService;
    private final PersonRepository personRepository;

    public OwnerVisitsUiController(VisitsService visitsService, PersonRepository personRepository) {
        this.visitsService = visitsService;
        this.personRepository = personRepository;
    }

    @GetMapping
    public String page(@PathVariable Long ownerId, Model model) {
        Person owner = personRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        model.addAttribute("owner", owner);
        model.addAttribute("visits", visitsService.getVisitsForOwner(ownerId));

        return "owner-visits";
    }
}
