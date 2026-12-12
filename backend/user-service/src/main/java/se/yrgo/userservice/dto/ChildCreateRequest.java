package se.yrgo.userservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record ChildCreateRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        LocalDate dateOfBirth,
        String notes,
        @NotNull Long classId,
        List<Long> parentIds,
        List<@Valid NewGuardian> newParents
) {}
