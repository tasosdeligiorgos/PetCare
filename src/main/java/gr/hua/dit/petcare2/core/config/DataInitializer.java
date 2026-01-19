package gr.hua.dit.petcare2.core.config;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(PersonRepository personRepository,
                                PasswordEncoder passwordEncoder, PetRepository petRepository) {
        return args -> {

            if (personRepository.count() > 0) return;

            // OWNER user
            Person owner = new Person();
            owner.setFirstName("Owner");
            owner.setLastName("One");
            owner.setEmail("owner1@petcare.local");
            owner.setUsername("owner1");
            owner.setPassword(passwordEncoder.encode("1234"));
            owner.setPhoneNumber("6900000001");
            owner.setAddress("Athens");
            owner.setPersonType(PersonType.OWNER);

            // VET user
            Person vet = new Person();
            vet.setFirstName("Vet");
            vet.setLastName("One");
            vet.setEmail("vet1@petcare.local");
            vet.setUsername("vet1");
            vet.setPassword(passwordEncoder.encode("1234"));
            vet.setPhoneNumber("6900000002");
            vet.setAddress("Athens");
            vet.setPersonType(PersonType.VET);


            personRepository.save(owner);
            personRepository.save(vet);

            Pet pet = new Pet();
            pet.setName("Buddy");
            pet.setSpecies("Dog");
            pet.setBreed("Golden Retriever");
            pet.setAge(3);
            pet.setOwner(owner);
            pet.setActive(true);

            petRepository.save(pet);

            System.out.println("Default users created:");
            System.out.println("OWNER -> owner1 / 1234");
            System.out.println("VET   -> vet1 / 1234");
            System.out.println("Pet created for owner1: Buddy");

        };
    }
}
