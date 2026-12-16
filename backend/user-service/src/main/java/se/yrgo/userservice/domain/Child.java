package se.yrgo.userservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Child {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    private LocalDate dateOfBirth;
    private String notes;
    @ManyToMany
    @JoinTable(
            name = "parents_children",
            joinColumns = @JoinColumn(name = "child_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )    private Set<User> guardians = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolGroup enrolledClass;

    public Child() {
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Set<User> getGuardians() {
        return guardians;
    }

    public SchoolGroup getEnrolledClass() {
        return enrolledClass;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getNotes() {
        return notes;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setEnrolledClass(SchoolGroup enrolledClass) {
        this.enrolledClass = enrolledClass;
    }
}
