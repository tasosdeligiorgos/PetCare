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
public class VetDashboardController {

    private final PersonRepository personRepository;

    public VetDashboardController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @GetMapping("/ui/vet")
    public String vetDashboard(Authentication auth, Model model) {
        Person loggedVetPerson = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (loggedVetPerson.getPersonType() != PersonType.VET) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a VET");
        }

        model.addAttribute("vet", loggedVetPerson);
        return "vet-dashboard";
    }
}
