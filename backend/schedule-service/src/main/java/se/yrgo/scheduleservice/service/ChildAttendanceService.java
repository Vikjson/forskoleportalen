package se.yrgo.scheduleservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scheduleservice.client.UserServiceClient;
import se.yrgo.scheduleservice.data.AbsenceRepository;
import se.yrgo.scheduleservice.data.AttendanceRepository;
import se.yrgo.scheduleservice.data.ScheduleEntryRepository;
import se.yrgo.scheduleservice.domain.Absence;
import se.yrgo.scheduleservice.domain.ChildAttendance;
import se.yrgo.scheduleservice.domain.ScheduleEntry;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.security.ChildAccessService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChildAttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final ScheduleEntryRepository scheduleEntryRepository;
    private final AbsenceRepository absenceRepository;
    private final ChildAccessService childAccessService;
    private final UserServiceClient userServiceClient;

    public ChildAttendanceService(
            AttendanceRepository attendanceRepository,
            ScheduleEntryRepository scheduleEntryRepository,
            AbsenceRepository absenceRepository,
            ChildAccessService childAccessService,
            UserServiceClient userServiceClient) {

        this.attendanceRepository = attendanceRepository;
        this.scheduleEntryRepository = scheduleEntryRepository;
        this.absenceRepository = absenceRepository;
        this.childAccessService = childAccessService;
        this.userServiceClient = userServiceClient;
    }

    @Transactional(readOnly = true)
    public List<TodayDto> today() {

        LocalDate today = LocalDate.now();

        List<ChildDto> children = userServiceClient.getAllMyChildren();

        if (children.isEmpty()) {
            return List.of();
        }

        List<Long> ids = children.stream()
                .map(ChildDto::id)
                .toList();

        Map<Long, ScheduleEntry> planned =
                scheduleEntryRepository.findForChildrenOnDate(ids, today)
                        .stream()
                        .collect(Collectors.toMap(
                                e -> e.getSchedule().getChildId(),
                                Function.identity(),
                                (a, b) -> a
                        ));

        Map<Long, ChildAttendance> actual =
                attendanceRepository.findForChildrenOnDate(ids, today)
                        .stream()
                        .collect(Collectors.toMap(
                                ChildAttendance::getChildId,
                                Function.identity()
                        ));

        Map<Long, Absence> absent =
                absenceRepository.findForChildrenOnDate(ids, today)
                        .stream()
                        .collect(Collectors.toMap(
                                Absence::getChildId,
                                Function.identity(),
                                (a, b) -> a
                        ));

        return children.stream().map(c -> {

            ScheduleEntry p = planned.get(c.id());
            ChildAttendance a = actual.get(c.id());
            Absence absence = absent.get(c.id());

            return new TodayDto(
                    c.id(),
                    c.fullName(),
                    c.className(),
                    p == null ? null : p.getDropOffTime(),
                    p == null ? null : p.getPickUpTime(),
                    a == null ? null : a.getCheckedInAt(),
                    a == null ? null : a.getCheckedOutAt(),
                    absence == null ? null : absence.getType().name()
            );

        }).toList();
    }

    @Transactional(readOnly = true)
    public List<ChildAttendanceDto> history(Long childId) {

        childAccessService.checkChildAccess(childId);

        return attendanceRepository
                .findTop30ByChildIdOrderByAttendanceDateDesc(childId)
                .stream()
                .map(ChildAttendanceService::toDto)
                .toList();
    }

    public ChildAttendanceDto checkIn(Long childId) {

        ChildDto child = childAccessService.checkChildAccess(childId);

        LocalDate today = LocalDate.now();

        ChildAttendance ca = attendanceRepository
                .findByChildIdAndAttendanceDate(childId, today)
                .orElseGet(() -> new ChildAttendance(childId, today));

        if (ca.getCheckedInAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    child.fullName() + " is already checked in today"
            );
        }

        ca.setCheckedInAt(LocalDateTime.now());

        ChildAttendance saved = attendanceRepository.save(ca);

        return toDto(saved);
    }

    public ChildAttendanceDto checkOut(Long childId) {

        ChildDto child = childAccessService.checkChildAccess(childId);

        ChildAttendance ca = attendanceRepository
                .findByChildIdAndAttendanceDate(childId, LocalDate.now())
                .filter(x -> x.getCheckedInAt() != null)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        child.fullName() + " is not checked in today"
                ));

        if (ca.getCheckedOutAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    child.fullName() + " is already checked out today"
            );
        }

        ca.setCheckedOutAt(LocalDateTime.now());

        return toDto(attendanceRepository.save(ca));
    }

    public ChildAttendanceDto update(
            Long id,
            ChildAttendanceUpdateRequest req) {

        ChildAttendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance not found"
                ));

        childAccessService.checkChildAccess(attendance.getChildId());

        attendance.setAttendanceDate(req.attendanceDate());
        attendance.setCheckedInAt(req.checkedInAt());
        attendance.setCheckedOutAt(req.checkedOutAt());

        return toDto(attendanceRepository.save(attendance));
    }

    public void delete(Long id) {

        ChildAttendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance not found"
                ));

        childAccessService.checkChildAccess(attendance.getChildId());

        attendanceRepository.delete(attendance);
    }

    private static ChildAttendanceDto toDto(ChildAttendance a) {

        return new ChildAttendanceDto(
                a.getId(),
                a.getChildId(),
                a.getAttendanceDate(),
                a.getCheckedInAt(),
                a.getCheckedOutAt()
        );
    }
}