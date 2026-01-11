package gr.hua.dit.petcare2.core.service;

import gr.hua.dit.petcare2.core.model.*;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.repository.VisitsRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VisitsService {

    private final VisitsRepository visitsRepository;
    private final PetRepository petRepository;
    private final PersonRepository personRepository;

    public VisitsService(VisitsRepository visitsRepository, PetRepository petRepository, PersonRepository personRepository) {
        this.visitsRepository = visitsRepository;
        this.petRepository = petRepository;
        this.personRepository = personRepository;
    }

    public Visits createVisits(Long petId, Long vetId, LocalDateTime startTime, String description) {

        //Βρισκω το ζωο
        Pet pet = petRepository.findById(petId).orElseThrow(()-> new RuntimeException("Pet not found"));

        //Βρισκω τον κτηνιατρο
        Person vet = personRepository.findById(vetId).orElseThrow(()-> new RuntimeException("Vet not found"));


        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("You cannot book a visit in the past.");
        }




        //Δεν μπορεις να κλεισεις ραντεβου για με Owner για vet.....
        if (!vet.getPersonType().equals(PersonType.VET)) {
            throw new RuntimeException("Selected person is not a vet");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Visit must be in the future");
        }


        //Ελεγχος επικαλυψεις των ραντεβου σε περιπτωηση που ο vet εχει κιαλλο ραντεβου την ιδια ωρα
        boolean vetBusy = visitsRepository.existsByVetAndStartTime(vet, startTime);

        //Conflict check: κανένα άλλο visit του vet σε ±30'
        if (visitsRepository.hasConflict(vet, startTime)) {
            throw new IllegalStateException("This vet is not available within 30 minutes of the selected time.");
        }

        //Μας δινει την λιστα με τα ραντεβου ενος ζωο απο το πιο προσφατο
        List<Visits> petVisits = visitsRepository.findByPetOrderByStartTimeDesc(pet);


        //Αν το ραντεβου ηταν λιγοτερο απο 12 ωρες μην επιτρεψεις αλλο
        if(!petVisits.isEmpty()){
            Visits lastVisit = petVisits.get(0);

            Duration duration = Duration.between(lastVisit.getStartTime(), startTime);

            if(duration.toHours() < 12) {
                throw new RuntimeException("Pet must wait at least 12 hours between visits");
            }
        }

        //Δημιουργω και αποθηκευω το ραντεβου
        Visits visits = new Visits();
        visits.setPet(pet);
        visits.setVet(vet);
        visits.setStartTime(startTime);
        visits.setDescription(description);
        visits.setStatus(VisitStatus.PENDING);

        return visitsRepository.save(visits);
    }

    // Ιστορικό επισκέψεων για ένα pet
    @Transactional(readOnly = true)
    public List<Visits> getVisitsForPet(Long petId) {
        // Μπορούμε είτε να φορτώσουμε το Pet, είτε να πάμε κατευθείαν με το id.
        Pet pet = petRepository.findById(petId).orElseThrow(() -> new RuntimeException("Pet not found"));

        // Εδώ πάμε κατευθείαν με το id:
        return visitsRepository.findByPet_IdOrderByStartTimeDesc(petId);
    }

    // Ιστορικό επισκέψεων για όλα τα pets ενός owner
    public List<Visits> getVisitsForOwner(Long ownerId) {
        // Προαιρετικά: έλεγχος ότι ο owner υπάρχει και είναι OWNER
        Person owner = personRepository.findById(ownerId).orElseThrow(() -> new RuntimeException("Owner not found"));

        if (owner.getPersonType() != PersonType.OWNER) {
            throw new RuntimeException("Person is not an owner");
        }

        return visitsRepository.findByPet_Owner_IdOrderByStartTimeDesc(ownerId);
    }

    @Transactional(readOnly = true)
    public List<Visits> getVisitsForVet(Long vetId) {
        Person vet = personRepository.findById(vetId)
                .orElseThrow(() -> new RuntimeException("Vet not found"));

        if (vet.getPersonType() != PersonType.VET) {
            throw new RuntimeException("Person is not a vet");
        }

        return visitsRepository.findByVet(vet);
    }


    @Transactional
    public Visits updateStatus(Long visitId, VisitStatus status) {
        Visits v = visitsRepository.findById(visitId)
                .orElseThrow(() -> new RuntimeException("Visit not found"));

        // μην αλλάζει αν είναι ήδη τελειωμένο
        if (v.getStatus() == VisitStatus.COMPLETED || v.getStatus() == VisitStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change status of a completed/cancelled visit.");
        }

        v.setStatus(status);
        return visitsRepository.save(v);
    }

    @Transactional
    public Visits updateStatusAsVet(String username, Long visitId, VisitStatus status) {
        Person vet = personRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (vet.getPersonType() != PersonType.VET) {
            throw new RuntimeException("Not a vet");
        }

        Visits v = visitsRepository.findById(visitId)
                .orElseThrow(() -> new RuntimeException("Visit not found"));

        if (v.getVet() == null || v.getVet().getId() != vet.getId()) {
            throw new RuntimeException("You can update only your own visits");
        }

        v.setStatus(status);
        return visitsRepository.save(v);
    }

    @Transactional(readOnly = true)
    public List<Visits> getTodayVisitsForVet(Long vetId) {
        Person vet = personRepository.findById(vetId)
                .orElseThrow(() -> new RuntimeException("Vet not found"));

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        return visitsRepository.findByVetAndStartTimeBetween(vet, start, end);
    }


}
