package se.yrgo.communicationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ParentGroupRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 1000) String description,
        @NotEmpty List<Long> memberIds
) {
}
