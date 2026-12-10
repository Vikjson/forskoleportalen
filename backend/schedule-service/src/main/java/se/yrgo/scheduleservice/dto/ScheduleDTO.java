package se.yrgo.scheduleservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class ScheduleDTO {
    public record ScheduleDto(Long id, Long childId, LocalDate weekStartDate, LocalDateTime updatedAt,
                              List<EntryDto> entries) {
    }

    public record EntryRequest(@NotNull LocalDate entryDate, @NotNull LocalTime dropOffTime,
                               @NotNull LocalTime pickUpTime, String note) {
    }

    public record EntryDto(Long id, LocalDate entryDate, LocalTime dropOffTime, LocalTime pickUpTime, String note) {
    }

    public record SaveScheduleRequest(@NotNull LocalDate weekStart,
                                      @NotNull @Size(max = 5) List<@Valid EntryRequest> entries) {
    }

    public record ChildDto(Long id, String firstName, String lastName, Long classId, String className,
                           List<Long> parentIds, List<Long> teacherIds) {
        public String fullName() {
            return firstName + " " + lastName;
        }
    }
}
