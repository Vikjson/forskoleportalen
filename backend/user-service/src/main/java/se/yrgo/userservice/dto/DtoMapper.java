package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.schoolgroup.SchoolGroupDto;
import se.yrgo.userservice.dto.user.PersonDto;
import se.yrgo.userservice.dto.user.UserDto;

import java.util.stream.Collectors;

public class DtoMapper {
    public static UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getPhone(),
                user.getRole());
    }

    public static ChildDto toDto(Child child) {
        return new ChildDto(child.getId(), child.getFirstName(), child.getLastName(), child.getDateOfBirth(),
                child.getNotes(), child.getEnrolledClass().getId(), child.getEnrolledClass().getClassName(),
                child.getGuardians().stream()
                        .map(g -> new PersonDto(g.getId(), g.getFullName()))
                        .toList(),
                child.getEnrolledClass().getTeachers().stream()
                        .map(t -> new PersonDto(t.getId(), t.getFullName()))
                        .toList(),
                child.getGuardians().stream().map(User::getId).toList(),
                child.getEnrolledClass().getTeachers().stream().map(User::getId).toList());
    }

    public static SchoolGroupDto toDto(SchoolGroup schoolGroup) {
        return new SchoolGroupDto(schoolGroup.getId(), schoolGroup.getClassName(), schoolGroup.getDescription(),
                schoolGroup.getTeachers().stream()
                        .map(t -> new PersonDto(t.getId(), t.getFullName()))
                        .collect(Collectors.toUnmodifiableSet()));

    }
}
