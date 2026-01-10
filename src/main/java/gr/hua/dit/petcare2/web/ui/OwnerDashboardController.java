package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class OwnerDashboardController {

    private final PersonRepository personRepository;

    public OwnerDashboardController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @GetMapping("/ui/owner")
    public String ownerDashboard(Authentication auth, Model model) {
        Person owner = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (owner.getPersonType() != PersonType.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an OWNER");
        }

        model.addAttribute("owner", owner);
        return "owner-dashboard";
    }
}
