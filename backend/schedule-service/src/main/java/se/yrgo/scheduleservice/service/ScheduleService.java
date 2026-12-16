package se.yrgo.scheduleservice.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scheduleservice.data.ScheduleRepository;
import se.yrgo.scheduleservice.domain.Schedule;
import se.yrgo.scheduleservice.domain.ScheduleEntry;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.messaging.ScheduleUpdatedEvent;
import se.yrgo.scheduleservice.security.ChildAccessService;
import se.yrgo.scheduleservice.security.CurrentUser;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ChildAccessService childAccessService;
    private final NotificationProducer notificationProducer;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           ChildAccessService childAccessService, NotificationProducer notificationProducer) {
        this.scheduleRepository = scheduleRepository;
        this.childAccessService = childAccessService;
        this.notificationProducer = notificationProducer;
    }

    @Transactional(readOnly = true)
    public ScheduleDto getWeek(Long childId, LocalDate anyDayInWeek) {
        childAccessService.checkChildAccess(childId);
        LocalDate weekStart = monday(anyDayInWeek);
        return scheduleRepository.findByChildIdAndWeekStartDate(childId, weekStart)
                .map(ScheduleService::toDto)
                .orElse(new ScheduleDto(null, childId, weekStart, null, List.of()));
    }

    public ScheduleDto saveWeek(Long childId, SaveScheduleRequest request) {
        ChildDto child = childAccessService.checkChildAccess(childId);

        LocalDate weekStart = request.weekStart();
        validate(weekStart, request.entries());

        // Find existing schedule or create a new one
        Schedule schedule = scheduleRepository
                .findByChildIdAndWeekStartDate(childId, weekStart)
                .orElseGet(() -> new Schedule(childId, weekStart));

        // Keep track of dates included in the new request
        Set<LocalDate> requestedDates = new HashSet<>();

        for (EntryRequest e : request.entries()) {
            if (e.entryDate().isBefore(LocalDate.now())) {
                continue; // passed days are locked
            }
            requestedDates.add(e.entryDate());

            // Find an existing entry for this date
            ScheduleEntry existingEntry = schedule.getScheduleEntries()
                    .stream()
                    .filter(entry -> entry.getEntryDate().equals(e.entryDate()))
                    .findFirst()
                    .orElse(null);

            if (existingEntry != null) {
                // Update existing entry instead of inserting a duplicate
                existingEntry.setDropOffTime(e.dropOffTime());
                existingEntry.setPickUpTime(e.pickUpTime());
                existingEntry.setNote(e.note());
            } else {
                // Insert only if this date does not already exist
                ScheduleEntry newEntry = new ScheduleEntry(
                        e.entryDate(),
                        e.dropOffTime(),
                        e.pickUpTime(),
                        e.note()
                );

                schedule.addEntry(newEntry);
            }
        }

        // Remove entries that are no longer included, but keep passed days
        for (ScheduleEntry entry : new ArrayList<>(schedule.getScheduleEntries())) {
            if (!entry.getEntryDate().isBefore(LocalDate.now())
                    && !requestedDates.contains(entry.getEntryDate())) {
                schedule.removeEntry(entry);
            }
        }

        Schedule saved = scheduleRepository.save(schedule);

        notificationProducer.sendScheduleUpdated(
                new ScheduleUpdatedEvent(
                        child.id(),
                        child.fullName(),
                        weekStart,
                        CurrentUser.name(),
                        getRecipientIds(child)
                )
        );

        return toDto(saved);
    }

    public void delete(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        childAccessService.checkChildAccess(schedule.getChildId());
        if (schedule.getWeekStartDate().isBefore(LocalDate.now())) {
            throw badRequest("Det går inte att ta bort ett schema för en vecka som har börjat");
        }
        scheduleRepository.delete(schedule);
    }

    private void validate(LocalDate weekStart, List<EntryRequest> entries) {
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw badRequest("weekStart måste vara en måndag");
        }

        LocalDate today = LocalDate.now();
        if (weekStart.plusDays(4).isBefore(today)) {
            throw badRequest("Det går inte att ändra scheman för veckor som har passerat");
        }
        if (weekStart.isAfter(today.plusMonths(8))) {
            throw badRequest("Schemat kan läggas högst åtta månader framåt");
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

    private List<Long> getRecipientIds(ChildDto child) {
        return java.util.stream.Stream.concat(
                child.parentIds().stream(),
                child.teacherIds().stream()
        ).distinct().toList();
    }
}
