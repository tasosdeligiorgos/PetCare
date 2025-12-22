package gr.hua.dit.petcare2.web.ui;


import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.service.PetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    //Create pet
    @PostMapping
    public ResponseEntity<Pet> createPet(@Valid @RequestBody CreatePetRequest request) {

        Pet pet = new Pet();
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());

        Pet created = petService.createPet(request.getOwnerId(), pet);

        return ResponseEntity.ok(created);
    }

    //get pet by id
    @GetMapping("/{id}")
    public ResponseEntity<Pet> getPetById(@PathVariable("id") Long id) {
        Pet pet = petService.getPetById(id);
        return ResponseEntity.ok(pet);
    }

    //get all pets of an owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Pet>> getPetsByOwner(@PathVariable("ownerId")  Long ownerId) {
        List<Pet> pets = petService.getPetsByOwner(ownerId);
        return ResponseEntity.ok(pets);
    }

    //Update pet
    @PutMapping("/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable("id") Long id, @Valid @RequestBody UpdatePetRequest request) {
        Pet updatedData = new Pet();
        updatedData.setName(request.getName());
        updatedData.setSpecies(request.getSpecies());
        updatedData.setBreed(request.getBreed());
        updatedData.setAge(request.getAge());

        Pet updated = petService.updatePet(id, updatedData);

        return ResponseEntity.ok(updated);
    }


    //Delete id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable("id") Long id) {
        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }



    public static class UpdatePetRequest {

        @NotBlank
        private String name;

        @NotBlank
        private String species;

        @NotBlank
        private String breed;

        @Min(0)
        private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getSpecies() { return species; }
        public void setSpecies(String species) { this.species = species; }

        public String getBreed() { return breed; }
        public void setBreed(String breed) { this.breed = breed; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    //DTOs μεσα στον Controller για ευκολια
    public static class CreatePetRequest {

        @NotNull
        private Long ownerId;

        @NotBlank
        private String name;

        @NotBlank
        private String species;

        @NotBlank
        private String breed;

        @Min(0)
        private int age;

        public Long getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(Long ownerId) {
            this.ownerId = ownerId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSpecies() {
            return species;
        }

        public void setSpecies(String species) {
            this.species = species;
        }

        public String getBreed() {
            return breed;
        }

        public void setBreed(String breed) {
            this.breed = breed;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}
