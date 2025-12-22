package gr.hua.dit.petcare2.core.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "visits", uniqueConstraints = {}, indexes = {})
public class Visits {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private Person vet;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(name = "description", nullable = false, length = 100)
    private String description;

    @Column(name = "start_Time", nullable = false)
    private LocalDateTime startTime;

    @Enumerated(EnumType.STRING)
    private VisitStatus status;

    public Visits() {};


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public Person getVet() {
        return vet;
    }

    public void setVet(Person person) {
        this.vet = person;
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

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Visit :" + this.getVet().getFirstName() + " " + this.getVet().getLastName();
    }
}
