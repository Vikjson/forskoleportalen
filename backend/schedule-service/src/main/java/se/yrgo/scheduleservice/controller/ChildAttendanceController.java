package se.yrgo.scheduleservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.service.ChildAttendanceService;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class ChildAttendanceController {
    private final ChildAttendanceService childAttendanceService;

    public ChildAttendanceController(ChildAttendanceService childAttendanceService) {
        this.childAttendanceService = childAttendanceService;
    }

    @GetMapping("/today")
    @PreAuthorize("hasRole('TEACHER')")
    public List<TodayDto> today() {
        return childAttendanceService.today();
    }

    @GetMapping("/child/{childId}/history")
    @PreAuthorize("hasRole('TEACHER')")
    public List<ChildAttendanceDto> history(@PathVariable Long childId) {
        return childAttendanceService.history(childId);
    }

    @PostMapping("/{childId}/check-in")
    @PreAuthorize("hasRole('TEACHER')")
    public ChildAttendanceDto checkIn(@PathVariable Long childId) {
        return childAttendanceService.checkIn(childId);
    }

    @PostMapping("/{childId}/check-out")
    @PreAuthorize("hasRole('TEACHER')")
    public ChildAttendanceDto checkOut(@PathVariable Long childId) {
        return childAttendanceService.checkOut(childId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ChildAttendanceDto update(
            @PathVariable Long id,
            @RequestBody ChildAttendanceUpdateRequest request) {
        return childAttendanceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        childAttendanceService.delete(id);
    }

}
