package se.yrgo.scheduleservice.controller;

import org.springframework.http.HttpStatus;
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
    public List<TodayDto> today() {
        return childAttendanceService.today();
    }

    @PostMapping("/{childId}/check-in")
    public ChildAttendanceDto checkIn(@PathVariable Long childId) {
        return childAttendanceService.checkIn(childId);
    }

    @PostMapping("/{childId}/check-out")
    public ChildAttendanceDto checkOut(@PathVariable Long childId) {
        return childAttendanceService.checkOut(childId);
    }

    @PutMapping("/{id}")
    public ChildAttendanceDto update(
            @PathVariable Long id,
            @RequestBody ChildAttendanceUpdateRequest request) {
        return childAttendanceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        childAttendanceService.delete(id);
    }

}
