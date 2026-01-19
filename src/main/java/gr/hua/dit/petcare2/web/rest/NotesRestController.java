package gr.hua.dit.petcare2.web.rest;

import gr.hua.dit.petcare2.core.model.Notes;
import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.service.NotesService;
import gr.hua.dit.petcare2.web.rest.dto.CreateNoteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotesRestController {

    private final NotesService notesService;
    private final PersonRepository personRepository;

    public NotesRestController(NotesService notesService, PersonRepository personRepository) {
        this.notesService = notesService;
        this.personRepository = personRepository;
    }

    // GET /api/pets/{petId}/notes
    @GetMapping("/pets/{petId}/notes")
    public List<Notes> list(@PathVariable Long petId) {
        return notesService.getNotesForPet(petId);
    }

    // POST /api/pets/{petId}/notes  (μόνο VET)
    @PostMapping("/pets/{petId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public Notes create(@PathVariable Long petId,
                        @RequestBody CreateNoteRequest req,
                        Authentication auth) {

        Person logged = personRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (logged.getPersonType() != PersonType.VET) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only VET can add notes");
        }

        return notesService.addNote(logged.getId(), petId, req.text);
    }

}
