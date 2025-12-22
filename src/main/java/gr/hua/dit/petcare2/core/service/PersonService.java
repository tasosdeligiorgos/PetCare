package gr.hua.dit.petcare2.core.service;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonService {
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional
    public Person createPerson(Person person) {
        if (personRepository.existsByUsername(person.getUsername())) {
            throw new RuntimeException("Username is already in use");
        }

        if (personRepository.existsByEmail(person.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }


        // Εδώ αργότερα μπορουμε να βάλουμε hash password (BCrypt κλπ)
        // person.setPassword(passwordEncoder.encode(person.getPassword()));
        //---------------------------------------------------------------------

        return personRepository.save(person);

    }

    public Person getPersonById(Long id) {
        return personRepository.findById(id).orElseThrow(() -> new RuntimeException("No person found with id: " + id));
    }

    public List<Person> getAllVets() {
        return personRepository.findByPersonType(PersonType.VET);
    }

    public List<Person> getAllOwners() {
        return personRepository.findByPersonType(PersonType.OWNER);
    }

    @Transactional
    public void deletePerson(Long id) {
        if (!personRepository.existsById(id)) {
            throw new RuntimeException("No person found with id: " + id);
        }
        personRepository.deleteById(id);
    }

}