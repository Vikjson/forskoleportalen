package se.yrgo.communicationservice.dto;

import java.util.List;

public record ChildDto(
        Long id,
        String firstName,
        Long classId,
        List<Long> parentIds
) {
}