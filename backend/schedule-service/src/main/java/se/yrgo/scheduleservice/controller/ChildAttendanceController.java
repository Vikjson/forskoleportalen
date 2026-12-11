package se.yrgo.scheduleservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

    @GetMapping("/{childId}/check-in")
    public ChildAttendanceDto checkIn(@PathVariable Long childId) {
        return childAttendanceService.checkIn(childId);
    }

    @GetMapping("/{childId}/check-out")
    public ChildAttendanceDto checkOut(@PathVariable Long childId) {
        return childAttendanceService.checkOut(childId);
    }

}
