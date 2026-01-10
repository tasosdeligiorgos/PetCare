package gr.hua.dit.petcare2.web;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.repository.VisitsRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final PersonRepository personRepository;
    private final PetRepository petRepository;
    private final VisitsRepository visitsRepository;

    public TestController(PersonRepository personRepository, PetRepository petRepository, VisitsRepository visitsRepository) {
        this.personRepository = personRepository;
        this.petRepository = petRepository;
        this.visitsRepository = visitsRepository;
    }

    //Rest endpoint for testing
    @GetMapping(value ="test", produces = MediaType.TEXT_PLAIN_VALUE)
    public String test(){
        Person person = new Person();
        person.setId(null);//auto generated
        person.setFirstName("FirstName");
        person.setLastName("LastName");
        person.setAddress("Address");
        person.setPhoneNumber("1234567890");
        person.setEmail("Example@gmail.gr");
        person.setPassword("password");
        person.setUsername("username");
        person.setPersonType(PersonType.OWNER);

        person = this.personRepository.save(person);

        Person person1 = new Person();
        person1.setId(null);//auto generated
        person1.setFirstName("FirstName");
        person1.setLastName("LastName");
        person1.setAddress("Address");
        person1.setPhoneNumber("1234567890");
        person1.setEmail("Example@gmail.gr");
        person1.setPassword("password");
        person1.setUsername("username");
        person1.setPersonType(PersonType.VET);

        person = this.personRepository.save(person);
        person1 = this.personRepository.save(person1);

        Pet pet = new Pet();
        pet.setId(null);
        pet.setName("PetName");
        pet.setOwner(person);
        pet.setBreed("Breed");
        pet.setSpecies("Species");
        pet.setAge(12);

        pet = this.petRepository.save(pet);






        return person.toString() + person1.toString();


    }
}