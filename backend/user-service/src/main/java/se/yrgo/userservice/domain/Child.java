package se.yrgo.userservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public record Child(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        @Column(nullable = false)
        String firstName,
        @Column(nullable = false)
        String lastName,
//        String personalIdentityNumber,

        @JsonIgnore
        @ManyToMany(mappedBy = "children")
        Set<User> guardians,

        @ManyToOne
        @JoinColumn(name = "class_id")
        SchoolGroup enrolledClass
) {
}
