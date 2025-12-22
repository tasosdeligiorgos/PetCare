package gr.hua.dit.petcare2.web.ui;


import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.service.PersonService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    //Δημιουργω person(Owner or Vet)
    @PostMapping
    public ResponseEntity<Person> createPerson(@Valid @RequestBody CreatePersonRequest request) {

        Person person = new Person();
        person.setFirstName(request.getFirstName());
        person.setLastName(request.getLastName());
        person.setEmail(request.getEmail());
        person.setUsername(request.getUsername());
        person.setPassword(request.getPassword());
        person.setPhoneNumber(request.getPhoneNumber());
        person.setAddress(request.getAddress());
        person.setPersonType(request.getPersonType());

        Person created = personService.createPerson(person);

        return ResponseEntity.ok(created);
    }

    //Get person by id
    @GetMapping("/{id}")
    public ResponseEntity<Person> getPersonById(@PathVariable Long id) {
        Person person = personService.getPersonById(id);
        return ResponseEntity.ok(person);
    }

    //Get all vets
    @GetMapping("/vets")
    public ResponseEntity<List<Person>> getAllVets() {
        List<Person> vets = personService.getAllVets();
        return  ResponseEntity.ok(vets);
    }

    //Get all Owners
    @GetMapping("/owners")
    public ResponseEntity<List<Person>> getAllOwners() {
        List<Person> owners = personService.getAllOwners();
        return  ResponseEntity.ok(owners);
    }

    //Delete person
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable("id") Long id) {
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }

    public static class CreatePersonRequest {
        @NotBlank
        @Size(max = 20)
        private String firstName;

        @NotBlank
        @Size(max = 20)
        private String lastName;

        @NotBlank
        @Email
        @Size(max = 50)
        private String email;

        @NotBlank
        @Size(max = 30)
        private String username;

        @NotBlank
        @Size(max = 255)
        private String password;

        @NotBlank
        @Size(max = 20)
        private String phoneNumber;

        @NotBlank
        @Size(max = 100)
        private String address;

        @NotNull
        private PersonType personType; //Vet or Owner


        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public PersonType getPersonType() {
            return personType;
        }

        public void setPersonType(PersonType personType) {
            this.personType = personType;
        }
    }

}
