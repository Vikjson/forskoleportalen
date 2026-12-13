package se.yrgo.userservice.dto.child;

import java.util.List;

public record ChildDto(
        Long id,
        String firstName,
        String lastName,
        Long classId,
        String className,
        List<Long> parentIds,
        List<Long> teacherIds) {
}

