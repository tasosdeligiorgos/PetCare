package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PersonRepository personRepository;

    public HomeController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @GetMapping("/ui")
    public String home(Authentication auth) {
        Person p = personRepository.findByUsername(auth.getName()).orElseThrow();

        if (p.getPersonType() == PersonType.OWNER) {
            return "redirect:/ui/owners/" + p.getId() + "/pets";
        }

        if (p.getPersonType() == PersonType.VET) {
            return "redirect:/ui/vets/" + p.getId() + "/visits";
        }

        return "redirect:/login";
    }
}
