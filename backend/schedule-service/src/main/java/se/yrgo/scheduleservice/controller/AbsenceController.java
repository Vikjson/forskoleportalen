package se.yrgo.scheduleservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.scheduleservice.data.AbsenceRepository;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.service.AbsenceService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/absences")
public class AbsenceController {

    private final AbsenceService absenceService;

    public AbsenceController(AbsenceService absenceService, AbsenceRepository absenceRepository) {
        this.absenceService = absenceService;
    }

    @GetMapping("/child/{childId}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public List<AbsenceDto> getAbsencesForChild(@PathVariable Long childId,
                                                @RequestParam(required = false) LocalDate dayOfWeek) {
        return absenceService.absencesForChild(childId, dayOfWeek);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public AbsenceDto report(@Valid @RequestBody AbsenceRequest absenceRequest) {
        return absenceService.report(absenceRequest);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        absenceService.delete(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public AbsenceDto update(@PathVariable Long id,
                             @Valid @RequestBody AbsenceRequest absenceRequest) {
        return absenceService.update(id, absenceRequest);
    }

}
