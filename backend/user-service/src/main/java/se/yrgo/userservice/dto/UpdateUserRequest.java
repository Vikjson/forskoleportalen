package se.yrgo.userservice.dto;

public record UpdateUserRequest(
        String firstName,
        String lastName,
        String phone,
        String password
) {
}
