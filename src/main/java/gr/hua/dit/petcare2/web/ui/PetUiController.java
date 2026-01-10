package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.service.PetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/ui/owners/{ownerId}/pets")
public class PetUiController {

    private final PetService petService;
    private final PersonRepository personRepository;

    public PetUiController(PetService petService, PersonRepository personRepository) {
        this.petService = petService;
        this.personRepository = personRepository;
    }

    private Person requireLoggedOwner(Authentication auth, Long ownerId) {
        Person logged = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (logged.getPersonType() != PersonType.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an OWNER");
        }

        if (logged.getId() != ownerId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only access your own pets"
            );
        }

        return logged;
    }

    // Λίστα pets και φόρμα δημιουργίας
    @GetMapping
    public String listPets(@PathVariable("ownerId") Long ownerId,
                           Authentication auth,
                           Model model) {

        Person owner = requireLoggedOwner(auth, ownerId);

        List<Pet> pets = petService.getPetsByOwner(ownerId);

        model.addAttribute("owner", owner);
        model.addAttribute("pets", pets);
        model.addAttribute("petForm", new PetForm());

        return "pets"; // templates/pets.html
    }

    // Δημιουργία νέου pet
    @PostMapping
    public String createPet(@PathVariable("ownerId") Long ownerId,
                            Authentication auth,
                            @Valid @ModelAttribute("petForm") PetForm petForm,
                            BindingResult bindingResult,
                            Model model) {

        Person owner = requireLoggedOwner(auth, ownerId);

        if (bindingResult.hasErrors()) {
            List<Pet> pets = petService.getPetsByOwner(ownerId);
            model.addAttribute("owner", owner);
            model.addAttribute("pets", pets);
            return "pets";
        }

        Pet pet = new Pet();
        pet.setName(petForm.getName());
        pet.setSpecies(petForm.getSpecies());
        pet.setBreed(petForm.getBreed());
        pet.setAge(petForm.getAge());

        petService.createPet(ownerId, pet);

        return "redirect:/ui/owners/" + ownerId + "/pets";
    }

    // DTO για τη φόρμα (μόνο για UI)
    public static class PetForm {
        @NotBlank private String name;
        @NotBlank private String species;
        @NotBlank private String breed;
        @Min(0) private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSpecies() { return species; }
        public void setSpecies(String species) { this.species = species; }
        public String getBreed() { return breed; }
        public void setBreed(String breed) { this.breed = breed; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }
}
