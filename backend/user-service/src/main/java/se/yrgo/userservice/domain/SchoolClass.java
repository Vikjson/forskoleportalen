package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public record SchoolClass(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String className,
        @OneToMany(mappedBy = "enrolledClass")
        Set<Child> childrenInClass
) {
}
