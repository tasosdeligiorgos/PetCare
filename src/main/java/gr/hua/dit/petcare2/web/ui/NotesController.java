package gr.hua.dit.petcare2.web.ui;


import gr.hua.dit.petcare2.core.model.Notes;
import gr.hua.dit.petcare2.core.service.NotesService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NotesController {

    private final NotesService notesService;

    public NotesController(NotesService notesService) {
        this.notesService = notesService;
    }

    // ------------------------------
    // ADD NOTE (vet για pet)
    // ------------------------------
    @PostMapping
    public ResponseEntity<Notes> addNote(@Valid @RequestBody CreateNoteRequest request) {

        Notes note = notesService.addNote(
                request.getVetId(),
                request.getPetId(),
                request.getText()
        );

        return ResponseEntity.ok(note);
    }

    // ------------------------------
    // Ιστορικό σημειώσεων ενός pet
    // ------------------------------
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<Notes>> getNotesForPet(@PathVariable("petId") Long petId) {
        List<Notes> notes = notesService.getNotesForPet(petId);
        return ResponseEntity.ok(notes);
    }

    // ------------------------------
    // Σημειώσεις που έχει γράψει ένας vet
    // ------------------------------
    @GetMapping("/vet/{vetId}")
    public ResponseEntity<List<Notes>> getNotesForVet(@PathVariable("vetId") Long vetId) {
        List<Notes> notes = notesService.getNotesForVet(vetId);
        return ResponseEntity.ok(notes);
    }

    // ======================================
    // DTO
    // ======================================
    public static class CreateNoteRequest {

        @NotNull
        private Long vetId;

        @NotNull
        private Long petId;

        @NotBlank
        private String text;

        public Long getVetId() { return vetId; }
        public void setVetId(Long vetId) { this.vetId = vetId; }

        public Long getPetId() { return petId; }
        public void setPetId(Long petId) { this.petId = petId; }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

}
