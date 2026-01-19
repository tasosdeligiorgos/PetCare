package gr.hua.dit.petcare2.web.rest;

import gr.hua.dit.petcare2.core.model.Pet;
import gr.hua.dit.petcare2.core.service.PetService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetsRestController {

    private final PetService petService;

    public PetsRestController(PetService petService) {
        this.petService = petService;
    }

    //GET /api/owners/{ownerId}/pets
    @GetMapping("/owners/{ownerId}")
    public List<Pet> listPets(@PathVariable Long ownerId) {
        return petService.getPetsByOwner(ownerId);
    }

    //POST /api/owners/{ownerId}/pets
    @PostMapping("/owners/{ownerId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Pet createPet(@PathVariable Long ownerId, @RequestBody Pet pet) {
        return petService.createPet(ownerId, pet);
    }

    //GET /api/pets/{petId}
    @GetMapping("/{petId}")
    public Pet getPet(@PathVariable Long petId) {
        return petService.getPetById(petId);
    }

    //PUT /api/pets/{petId}
    @PutMapping("/{petId}")
    public Pet updatePet(@PathVariable Long petId, @RequestBody Pet pet) {
        return petService.updatePet(petId, pet);
    }

    //DELETE /api/pets/{petId}
    @DeleteMapping("/{petId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePet(@PathVariable Long petId) {
        petService.deletePet(petId);
    }
}
