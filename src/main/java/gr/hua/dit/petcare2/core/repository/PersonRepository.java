package gr.hua.dit.petcare2.core.repository;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Long> {


    Optional<Person> findByUsername(String username);

    List<Person> findByPersonType(PersonType personType);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
