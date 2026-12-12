package se.yrgo.userservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.domain.User;

import java.time.LocalDate;
import java.util.Set;

public record ChildDto(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String notes,
        @JsonIgnore
        Set<User> guardians,
        @JsonIgnore
        SchoolGroup enrolledClass) {
}
