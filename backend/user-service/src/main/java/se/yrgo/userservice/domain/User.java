package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public record User(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String username,
        @ManyToMany
        @JoinTable(
                name = "user_roles",
                joinColumns = @JoinColumn(name = "user_id"),
                inverseJoinColumns = @JoinColumn(name = "role_id")
        )
        Set<Role> roles
) {



}

