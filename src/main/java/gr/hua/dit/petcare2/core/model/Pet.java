package gr.hua.dit.petcare2.core.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pet", uniqueConstraints = {}, indexes = {})
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @Column(name = "species", nullable = false, length = 20)
    private String species;

    @Column(name = "breed", nullable = false, length = 30)
    private String breed;

    @Column(name = "age", nullable = false)
    private int age;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private Person owner;

    private boolean active = true;


    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person owner) {
        this.owner = owner;
    }

    public Pet() {};

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String toString() {
        return "Pet{" + this.id +  "," + this.name + "," + this.species + "," + this.breed  + "}";
    }
}
