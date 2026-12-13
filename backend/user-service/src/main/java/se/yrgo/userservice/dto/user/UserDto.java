package se.yrgo.userservice.dto.user;

import se.yrgo.userservice.domain.Role;

public record UserDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        Role role
) {
}
