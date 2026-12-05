package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.Role;

import java.util.Set;

public record UserDto(
        Long id,
        String username,
        String fullName,
        String email,
        Role role,
        Set<Child> children
) {
}
