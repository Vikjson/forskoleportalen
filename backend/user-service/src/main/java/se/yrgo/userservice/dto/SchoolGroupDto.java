package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.User;

import java.util.Set;

public record SchoolGroupDto(
        Long id,
        String name,
        String description,
        Set<User> teachers
) {
}
