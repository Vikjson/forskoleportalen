package se.yrgo.userservice.domain;

import org.jspecify.annotations.NonNull;

public enum Role {
    ADMIN,
    PARENT,
    TEACHER;

    public static Role fromString(@NonNull String roleName) {
        return Role.valueOf(roleName.trim().toUpperCase());
    }
}
