package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public record SchoolGroup(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        @Column(nullable = false, unique = true)
        String className,
        String description,

        @ManyToMany
        @JoinTable(
                name = "teachers_groups",
                joinColumns = @JoinColumn(name = "schoolgroup_id"),
                inverseJoinColumns = @JoinColumn(name = "user_id")
        )
        Set<User> teachers,

        @OneToMany(mappedBy = "enrolledClass")
        Set<Child> childrenInClass
) {
}
