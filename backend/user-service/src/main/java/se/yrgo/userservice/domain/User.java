package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public record User(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
//        String personalIdentityNumber,
        @Enumerated(EnumType.STRING)
        Role role,

        @ManyToMany
        @JoinTable(
                name = "parents_children",
                joinColumns = @JoinColumn(name = "user_id"),
                inverseJoinColumns = @JoinColumn(name = "child_id")
        )
        Set<Child> children,

        @ManyToMany(mappedBy = "teachers")
        Set<SchoolGroup> teacherForGroups
) {
}

