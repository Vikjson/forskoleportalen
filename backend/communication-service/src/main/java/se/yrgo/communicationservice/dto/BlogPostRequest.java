package se.yrgo.communicationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BlogPostRequest(
        @NotNull Long childId,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4000) String content,
        @Size(max = 1000) String imageUrl
) {
}