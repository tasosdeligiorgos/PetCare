package gr.hua.dit.petcare2.core.repository;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.model.Visits;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitsRepository extends JpaRepository<Visits, Long> {

    boolean existsByVetAndStartTime(Person vet, LocalDateTime startTime);

    List<Visits> findByPetOrderByStartTimeDesc(Pet pet);

    List<Visits> findByVet(Person vet);

    //ιστορικό ραντεβού για pet με βάση id
    List<Visits> findByPet_IdOrderByStartTimeDesc(Long petId);

    //ιστορικό ραντεβού για owner (όλα τα pets του)
    List<Visits> findByPet_Owner_IdOrderByStartTimeDesc(Long ownerId);

    List<Visits> findByVetAndStartTimeBetween(Person vet, LocalDateTime start, LocalDateTime end);

    default boolean hasConflict(Person vet, LocalDateTime start) {
        LocalDateTime from = start.minusMinutes(30);
        LocalDateTime to   = start.plusMinutes(30);
        return !findByVetAndStartTimeBetween(vet, from, to).isEmpty();
    }
}