package se.yrgo.userservice.dto.user;

public record UpdateUserRequest(
        String firstName,
        String lastName,
        String phone,
        String password
) {
}
