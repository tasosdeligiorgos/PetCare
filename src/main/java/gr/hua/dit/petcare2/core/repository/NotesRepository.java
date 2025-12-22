package gr.hua.dit.petcare2.core.repository;

import gr.hua.dit.petcare2.core.model.Notes;
import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotesRepository extends JpaRepository<Notes,Long> {

    List<Notes> findByPetOrderByIdDesc(Pet pet);

    List<Notes> findByVetOrderByIdDesc(Person vet);
}
