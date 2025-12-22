package gr.hua.dit.petcare2.core.model;

import jakarta.persistence.*;


@Entity
@Table(name = "notes", uniqueConstraints = {}, indexes = {})
public class Notes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private Person vet;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(name = "notes", nullable = false, length = 200)
    private String notes;


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Person getVet() {
        return vet;
    }

    public void setVet(Person vet) {
        this.vet = vet;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
