package gr.hua.dit.petcare2.core.config;

import gr.hua.dit.petcare2.core.model.*;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import gr.hua.dit.petcare2.core.repository.PetRepository;
import gr.hua.dit.petcare2.core.repository.VisitsRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(PersonRepository personRepository,
                                PasswordEncoder passwordEncoder, PetRepository petRepository, VisitsRepository visitsRepository) {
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

            Pet pet2 = new Pet();
            pet2.setName("Bob");
            pet2.setSpecies("Cat");
            pet2.setBreed("Agkuras");
            pet2.setAge(2);
            pet2.setOwner(owner);
            pet2.setActive(true);

            Visits visit = new Visits();
            visit.setPet(pet);
            visit.setVet(vet);
            visit.setDescription("Annual check-up");

            visit.setStartTime(LocalDateTime.now().plusDays(20).withHour(10).withMinute(0).withSecond(0).withNano(0));

            visit.setStatus(VisitStatus.PENDING);

            petRepository.save(pet);
            petRepository.save(pet2);
            visitsRepository.save(visit);




            System.out.println("Default users created:");
            System.out.println("OWNER -> owner1 / 1234");
            System.out.println("VET   -> vet1 / 1234");
            System.out.println("Pet created for owner1: Buddy");
            System.out.println("Pet created for owner1: Bob");
            System.out.println("Appointment created for Buddy");


        };
    }
}
