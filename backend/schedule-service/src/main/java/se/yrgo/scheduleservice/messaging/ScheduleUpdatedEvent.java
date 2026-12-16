package se.yrgo.scheduleservice.messaging;

import java.time.LocalDate;
import java.util.List;

public record ScheduleUpdatedEvent(
        Long childId,
        String childName,
        LocalDate weekStart,
        String updatedByName,
        List<Long> recipientIds
) {
}