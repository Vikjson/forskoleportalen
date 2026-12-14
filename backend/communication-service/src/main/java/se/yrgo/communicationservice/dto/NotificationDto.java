package se.yrgo.communicationservice.dto;

import se.yrgo.communicationservice.domain.Notification;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String title,
        String message,
        String link,
        boolean read,
        LocalDateTime createdAt
) {
    public static NotificationDto from(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getLink(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}