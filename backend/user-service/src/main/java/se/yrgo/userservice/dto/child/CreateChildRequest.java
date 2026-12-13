package se.yrgo.userservice.dto.child;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import se.yrgo.userservice.dto.NewGuardian;

import java.time.LocalDate;
import java.util.List;

public record CreateChildRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        LocalDate dateOfBirth,
        String notes,
        @NotNull Long classId,
        List<Long> parentIds,
        List<@Valid NewGuardian> newParents
) {}
