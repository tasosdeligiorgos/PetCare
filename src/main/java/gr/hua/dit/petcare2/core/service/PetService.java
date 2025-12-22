package gr.hua.dit.petcare2.core.service;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final PersonRepository personRepository;

    public PetService(PetRepository petRepository, PersonRepository personRepository) {
        this.petRepository = petRepository;
        this.personRepository = personRepository;
    }

    @Transactional
    public Pet createPet(Long ownerId, Pet petData) {

        // Βρίσκω τον ιδιοκτήτη
        Person owner = personRepository.findById(ownerId).orElseThrow(() -> new RuntimeException("Owner not found"));

        //Τσεκαρω αν ειναι owner και οχι vet
        if (owner.getPersonType() != PersonType.OWNER) {
            throw new RuntimeException("Person is not an owner");
        }

        // Συνδέω το pet με τον owner
        petData.setOwner(owner);

        // Αποθήκευση στη βάση
        return petRepository.save(petData);
    }

    // Επιστροφή συγκεκριμένου pet
    public Pet getPetById(Long petId) {
        return petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));
    }

    //ολα τα pets ενος owner
    public List<Pet> getPetsByOwner(Long ownerId) {
        return petRepository.findByOwner_Id(ownerId);
    }

    // Ενημέρωση στοιχείων pet
    @Transactional
    public Pet updatePet(Long petId, Pet updatedData) {
        Pet existing = petRepository.findById(petId).orElseThrow(() -> new RuntimeException("Pet not found"));

        existing.setName(updatedData.getName());
        existing.setSpecies(updatedData.getSpecies());
        existing.setBreed(updatedData.getBreed());
        existing.setAge(updatedData.getAge());

        return petRepository.save(existing);
    }

    // Διαγραφή pet
    @Transactional
    public void deletePet(Long petId) {
        if (!petRepository.existsById(petId)) {
            throw new RuntimeException("Pet not found");
        }
        petRepository.deleteById(petId);
    }
}
