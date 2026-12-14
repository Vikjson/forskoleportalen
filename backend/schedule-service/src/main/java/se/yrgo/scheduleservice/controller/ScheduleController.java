package se.yrgo.scheduleservice.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.service.ScheduleService;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/child/{childId}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ScheduleDto get(@PathVariable Long childId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dayOfWeek) {
        return scheduleService.getWeek(childId, dayOfWeek == null ? LocalDate.now() : dayOfWeek);
    }

    @PutMapping("/child/{childId}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ScheduleDto save(@PathVariable Long childId, @Valid @RequestBody SaveScheduleRequest req) {
        return scheduleService.saveWeek(childId, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        scheduleService.delete(id);
    }
}
