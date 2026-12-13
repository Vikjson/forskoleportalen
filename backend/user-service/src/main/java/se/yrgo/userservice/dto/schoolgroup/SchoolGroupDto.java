package se.yrgo.userservice.dto.schoolgroup;

import com.fasterxml.jackson.annotation.JsonIgnore;
import se.yrgo.userservice.domain.User;

import java.util.Set;

public record SchoolGroupDto(
        Long id,
        String name,
        String description,
        @JsonIgnore
        Set<User> teachers
) {
}
