package se.yrgo.communicationservice.dto;

import se.yrgo.communicationservice.domain.Announcement;
import se.yrgo.communicationservice.domain.TargetType;

import java.time.LocalDateTime;

public record AnnouncementDto(
        Long id,
        String title,
        String content,
        TargetType targetType,
        Long targetId,
        String targetName,
        Long authorId,
        String authorName,
        LocalDateTime createdAt
) {
    public static AnnouncementDto from(Announcement announcement) {
        return new AnnouncementDto(announcement.getId(), announcement.getTitle(), announcement.getContent(),
                announcement.getTargetType(), announcement.getTargetId(), announcement.getTargetName(),
                announcement.getAuthorId(), announcement.getAuthorName(), announcement.getCreatedAt());
    }
}
