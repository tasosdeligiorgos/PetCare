package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.service.NotesService;
import gr.hua.dit.petcare2.web.ui.dto.NoteForm;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/ui/pets/{petId}/notes")
public class NotesUiController {

    private final NotesService notesService;
    private final PetRepository petRepository;
    private final PersonRepository personRepository;

    public NotesUiController(NotesService notesService, PetRepository petRepository, PersonRepository personRepository) {
        this.notesService = notesService;
        this.petRepository = petRepository;
        this.personRepository = personRepository;
    }

    private Person requireLoggedUser(Authentication auth) {
        return personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Pet requireAccessToPet(Long petId, Person logged) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));

        // OWNER: μόνο τα δικά του pets
        if (logged.getPersonType() == PersonType.OWNER) {
            if (pet.getOwner() == null || pet.getOwner().getId() != logged.getId()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your pet");
            }
        }

        // VET: επιτρέπεται να βλέπει (εδώ το αφήνουμε γενικά)
        if (logged.getPersonType() != PersonType.OWNER && logged.getPersonType() != PersonType.VET) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }

        return pet;
    }

    @GetMapping
    public String page(@PathVariable Long petId, Authentication auth, Model model) {
        Person logged = requireLoggedUser(auth);
        Pet pet = requireAccessToPet(petId, logged);

        model.addAttribute("pet", pet);
        model.addAttribute("notes", notesService.getNotesForPet(petId));
        model.addAttribute("noteForm", new NoteForm());

        boolean canAdd = (logged.getPersonType() == PersonType.VET);
        model.addAttribute("canAdd", canAdd);

        return "pet-notes";
    }

    @PostMapping
    public String add(@PathVariable Long petId,
                      Authentication auth,
                      @ModelAttribute("noteForm") NoteForm form) {

        Person logged = requireLoggedUser(auth);
        requireAccessToPet(petId, logged);

        // ΜΟΝΟ VET μπορεί να προσθέτει
        if (logged.getPersonType() != PersonType.VET) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only VET can add notes");
        }

        // Δεν παίρνουμε vetId από τη φόρμα (ασφάλεια). Ο vet είναι ο logged-in.
        notesService.addNote(logged.getId(), petId, form.getText());

        return "redirect:/ui/pets/" + petId + "/notes";
    }
}
