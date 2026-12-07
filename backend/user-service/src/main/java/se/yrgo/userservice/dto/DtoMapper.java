package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.User;

public class DtoMapper {
    public static UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getPhone(),
                user.getRole());
    }
}
