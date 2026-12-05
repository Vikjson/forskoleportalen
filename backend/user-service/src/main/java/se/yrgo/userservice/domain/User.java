package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public record User(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String username,
        @Enumerated(EnumType.STRING)
        Role role
) {

    public enum Role {
        ADMIN,
        PARENT,
        TEACHER
    }
}

