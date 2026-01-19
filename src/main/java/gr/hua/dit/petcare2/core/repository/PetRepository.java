package gr.hua.dit.petcare2.core.repository;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {


    List<Pet> findByOwner_Id(Long ownerId);

    List<Pet> findByOwner(Person owner);

    List<Pet> findByOwnerIdAndActiveTrue(Long ownerId);

}
