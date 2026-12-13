package se.yrgo.userservice.dto.child;

import jakarta.validation.Valid;
import se.yrgo.userservice.dto.NewGuardian;

import java.time.LocalDate;
import java.util.List;

public record UpdateChildRequest(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String notes,
        Long classId,
        List<Long> parentIds,
        List<@Valid NewGuardian> newParents
) {
}
