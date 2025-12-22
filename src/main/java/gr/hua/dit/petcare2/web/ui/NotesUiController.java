package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.service.NotesService;
import gr.hua.dit.petcare2.web.ui.dto.NoteForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public String page(@PathVariable Long petId, Model model) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        model.addAttribute("pet", pet);
        model.addAttribute("notes", notesService.getNotesForPet(petId));
        model.addAttribute("vets", personRepository.findByPersonType(PersonType.VET));
        model.addAttribute("noteForm", new NoteForm());

        return "pet-notes";
    }

    @PostMapping
    public String add(@PathVariable Long petId, @ModelAttribute("noteForm") NoteForm form) {
        notesService.addNote(form.getVetId(), petId, form.getText());
        return "redirect:/ui/pets/" + petId + "/notes";
    }
}
