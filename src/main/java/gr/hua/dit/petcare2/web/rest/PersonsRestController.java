package gr.hua.dit.petcare2.web.rest;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonsRestController {

    private final PersonRepository personRepository;

    public PersonsRestController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    // GET /api/persons?type=VET  ή type=OWNER
    @GetMapping
    public List<Person> listByType(@RequestParam("type") PersonType type) {
        return personRepository.findByPersonType(type);
    }

    @GetMapping("/vets")
    public List<Person> vets() { return personRepository.findByPersonType(PersonType.VET); }

    @GetMapping("/owners")
    public List<Person> owners() { return personRepository.findByPersonType(PersonType.OWNER); }

}
