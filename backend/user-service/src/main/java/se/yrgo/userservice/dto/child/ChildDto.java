package se.yrgo.userservice.dto.child;

import se.yrgo.userservice.dto.user.PersonDto;

import java.time.LocalDate;
import java.util.List;

public record ChildDto(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String notes,
        Long classId,
        String className,
        List<PersonDto> guardians,
        List<PersonDto> teachers,
        List<Long> parentIds,
        List<Long> teacherIds) {
}

