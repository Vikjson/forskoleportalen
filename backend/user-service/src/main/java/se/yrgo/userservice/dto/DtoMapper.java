package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.User;

public class DtoMapper {
    public static UserDto toDto(User user) {
        return new UserDto(user.id(), user.email(), user.firstName(), user.lastName(), user.phone(),
                user.role());
    }
}
