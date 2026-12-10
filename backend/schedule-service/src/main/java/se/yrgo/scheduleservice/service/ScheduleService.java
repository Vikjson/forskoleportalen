package se.yrgo.scheduleservice.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scheduleservice.client.UserServiceClient;
import se.yrgo.scheduleservice.data.ScheduleRepository;
import se.yrgo.scheduleservice.domain.Schedule;
import se.yrgo.scheduleservice.domain.ScheduleEntry;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.http.ResponseEntity.badRequest;

@Service
@Transactional
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final UserServiceClient userServiceClient;

    public ScheduleService(ScheduleRepository scheduleRepository, UserServiceClient userServiceClient) {
        this.scheduleRepository = scheduleRepository;
        this.userServiceClient = userServiceClient;
    }

    @Transactional(readOnly = true)
    public ScheduleDto getWeek(Long childId, LocalDate anyDayInWeek) {
        userServiceClient.getChild(childId);
        LocalDate weekStart = monday(anyDayInWeek);
        return scheduleRepository.findByChildIdAndWeekStartDate(childId, weekStart)
                .map(ScheduleService::toDto)
                .orElse(new ScheduleDto(null, childId, weekStart, null, List.of()));
    }

    public ScheduleDto saveWeek(Long childId, SaveScheduleRequest request) {
        ChildDto child = userServiceClient.getChild(childId);
        LocalDate weekStart = request.weekStart();
        validate(weekStart, request.entries());

        // Find existing schedule or create a new one
        Schedule schedule = scheduleRepository
                .findByChildIdAndWeekStartDate(childId, weekStart)
                .orElseGet(() -> new Schedule(childId, weekStart));
        // Remove old entries
        schedule.getScheduleEntries().clear();
        for (EntryRequest e : request.entries()) {

            ScheduleEntry entry = new ScheduleEntry(
                    e.entryDate(),
                    e.dropOffTime(),
                    e.pickUpTime(),
                    e.note()
            );

            schedule.addEntry(entry);
        }
        Schedule saved = scheduleRepository.save(schedule);
        return toDto(saved);
    }

    public void delete(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        userServiceClient.getChild(schedule.getChildId());
        scheduleRepository.delete(schedule);
    }

    private void validate(LocalDate weekStart, List<EntryRequest> entries) {
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw badRequest("weekStart måste vara en måndag");
        }
        Set<LocalDate> dates = new HashSet<>();
        for (EntryRequest e : entries) {
            if (e.entryDate().isBefore(weekStart) || e.entryDate().isAfter(weekStart.plusDays(4))) {
                throw badRequest("Datum " + e.entryDate() + " ligger inte i veckan (mån-fre)");
            }
            if (!dates.add(e.entryDate())) {
                throw badRequest("Datum " + e.entryDate() + " finns flera gånger");
            }
            if (!e.dropOffTime().isBefore(e.pickUpTime())) {
                throw badRequest("Lämning måste vara före hämtning (" + e.entryDate() + ")");
            }
        }
    }

    static LocalDate monday(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static ScheduleDto toDto(Schedule schedule) {
        return new ScheduleDto(schedule.getId(), schedule.getChildId(),
                schedule.getWeekStartDate(), schedule.getUpdatedAt(),
                schedule.getScheduleEntries().stream()
                        .map(entry -> new EntryDto(entry.getId(), entry.getEntryDate(),
                                entry.getDropOffTime(), entry.getPickUpTime(), entry.getNote()))
                        .toList());
    }

    private static ResponseStatusException badRequest(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }
}
