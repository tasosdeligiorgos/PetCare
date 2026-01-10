package gr.hua.dit.petcare2.web.rest;

import gr.hua.dit.petcare2.core.model.Notes;
import gr.hua.dit.petcare2.core.service.NotesService;
import gr.hua.dit.petcare2.web.rest.dto.CreateNoteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotesRestController {

    private final NotesService notesService;

    public NotesRestController(NotesService notesService) {
        this.notesService = notesService;
    }

    // GET /api/pets/{petId}/notes
    @GetMapping("/pets/{petId}/notes")
    public List<Notes> list(@PathVariable Long petId) {
        return notesService.getNotesForPet(petId);
    }

    // POST /api/pets/{petId}/notes
    @PostMapping("/pets/{petId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public Notes create(@PathVariable Long petId, @RequestBody CreateNoteRequest req) {
        return notesService.addNote(req.vetId, petId, req.text);
    }
}
