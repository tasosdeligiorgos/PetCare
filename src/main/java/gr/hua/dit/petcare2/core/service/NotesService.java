package gr.hua.dit.petcare2.core.service;

import gr.hua.dit.petcare2.core.model.Notes;
import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.NotesRepository;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotesService {

    private final NotesRepository notesRepository;
    private final PersonRepository personRepository;
    private final PetRepository petRepository;

    public NotesService(NotesRepository notesRepository, PersonRepository personRepository, PetRepository petRepository) {
        this.notesRepository = notesRepository;
        this.personRepository = personRepository;
        this.petRepository = petRepository;
    }

    // Δημιουργία νέας σημείωσης από vet για συγκεκριμένο pet
    @Transactional
    public Notes addNote(Long vetId, Long petId, String text) {

        // Βρίσκω vet
        Person vet = personRepository.findById(vetId)
                .orElseThrow(() -> new RuntimeException("Vet not found"));

        if (vet.getPersonType() != PersonType.VET) {
            throw new RuntimeException("Person is not a vet");
        }

        // Βρίσκω pet
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        // Δημιουργώ note
        Notes note = new Notes();
        note.setVet(vet);
        note.setPet(pet);
        note.setNotes(text);

        return notesRepository.save(note);
    }

    // Όλες οι σημειώσεις για ένα pet (π.χ. ιστορικό υγείας)
    @Transactional(readOnly = true)
    public List<Notes> getNotesForPet(Long petId) {

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        return notesRepository.findByPetOrderByIdDesc(pet);
    }

    // Όλες οι σημειώσεις που έχει γράψει ένας vet (προαιρετικό)
    public List<Notes> getNotesForVet(Long vetId) {

        Person vet = personRepository.findById(vetId)
                .orElseThrow(() -> new RuntimeException("Vet not found"));

        if (vet.getPersonType() != PersonType.VET) {
            throw new RuntimeException("Person is not a vet");
        }

        return notesRepository.findByVetOrderByIdDesc(vet);
    }

}