package se.yrgo.userservice.dto.schoolgroup;

import se.yrgo.userservice.dto.user.PersonDto;

import java.util.Set;

public record SchoolGroupDto(
        Long id,
        String name,
        String description,
        Set<PersonDto> teachers
) {
}
