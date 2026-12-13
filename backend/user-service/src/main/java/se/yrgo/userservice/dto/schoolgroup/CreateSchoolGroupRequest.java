package se.yrgo.userservice.dto.schoolgroup;

import jakarta.validation.constraints.NotBlank;

public record CreateSchoolGroupRequest(
        @NotBlank String name, String description
) {
}
