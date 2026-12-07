package se.yrgo.userservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public class Child {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false)
    String firstName;
    @Column(nullable = false)
    String lastName;
//        String personalIdentityNumber,

    @JsonIgnore
    @ManyToMany(mappedBy = "children")
    Set<User> guardians;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    SchoolGroup enrolledClass;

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
}
