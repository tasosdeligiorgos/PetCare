package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class NavController {

    private final PersonRepository personRepository;

    public NavController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    private Person current(Authentication auth) {
        return personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    // OWNER: My Pets (χωρίς να φαίνεται id στο link)
    @GetMapping("/ui/owner/pets")
    public String ownerPets(Authentication auth) {
        Person p = current(auth);
        if (p.getPersonType() != PersonType.OWNER) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return "redirect:/ui/owners/" + p.getId() + "/pets";
    }

    // VET: My Visits (χωρίς να φαίνεται id στο link)
    @GetMapping("/ui/vet/visits")
    public String vetVisits(Authentication auth) {
        Person p = current(auth);
        if (p.getPersonType() != PersonType.VET) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return "redirect:/ui/vets/" + p.getId() + "/visits";
    }

    @GetMapping("/ui/vet/visits/today")
    public String vetVisitsToday(Authentication auth) {
        Person p = current(auth);
        if (p.getPersonType() != PersonType.VET) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return "redirect:/ui/vets/" + p.getId() + "/visits/today";
    }

}
