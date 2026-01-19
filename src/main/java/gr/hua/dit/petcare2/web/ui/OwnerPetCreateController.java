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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ui/owner/pets")
public class OwnerPetCreateController {

    private final PersonRepository personRepository;
    private final PetService petService;

    public OwnerPetCreateController(PersonRepository personRepository, PetService petService) {
        this.personRepository = personRepository;
        this.petService = petService;
    }

    private Person requireLoggedOwner(Authentication auth) {
        Person owner = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (owner.getPersonType() != PersonType.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an OWNER");
        }
        return owner;
    }

    @GetMapping("/new")
    public String newPetForm(Authentication auth, Model model) {
        Person owner = requireLoggedOwner(auth);
        model.addAttribute("owner", owner);
        model.addAttribute("petForm", new PetForm());
        return "add-pet";
    }

    @PostMapping
    public String createPet(Authentication auth,
                            @Valid @ModelAttribute("petForm") PetForm petForm,
                            BindingResult bindingResult,
                            Model model) {

        Person owner = requireLoggedOwner(auth);

        if (bindingResult.hasErrors()) {
            model.addAttribute("owner", owner);
            return "add-pet";
        }

        Pet pet = new Pet();
        pet.setName(petForm.getName());
        pet.setSpecies(petForm.getSpecies());
        pet.setBreed(petForm.getBreed());
        pet.setAge(petForm.getAge());

        petService.createPet(owner.getId(), pet);

        return "redirect:/ui/owner?petCreated";
    }

    @PostMapping("/{petId}/delete")
    public String deletePet(Authentication auth, @PathVariable Long petId, RedirectAttributes ra) {
        Person owner = requireLoggedOwner(auth);
        petService.deletePet(petId);
        ra.addFlashAttribute("petDeletedMsg", "Pet archived successfully.");
        return "redirect:/ui/owner/pets";
    }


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
