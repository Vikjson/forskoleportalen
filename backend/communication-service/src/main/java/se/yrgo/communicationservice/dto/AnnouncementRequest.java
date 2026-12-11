package se.yrgo.communicationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import se.yrgo.communicationservice.domain.TargetType;

public record AnnouncementRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4000) String content,
        @NotNull TargetType targetType,
        Long targetId,
        String targetName
) {
}
