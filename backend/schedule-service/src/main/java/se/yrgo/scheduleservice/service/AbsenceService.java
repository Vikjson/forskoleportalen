package se.yrgo.scheduleservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scheduleservice.client.UserServiceClient;
import se.yrgo.scheduleservice.data.AbsenceRepository;
import se.yrgo.scheduleservice.domain.Absence;
import se.yrgo.scheduleservice.dto.ScheduleDTO.*;
import se.yrgo.scheduleservice.messaging.AbsenceReportedEvent;
import se.yrgo.scheduleservice.security.ChildAccessService;
import se.yrgo.scheduleservice.security.CurrentUser;

import java.time.LocalDate;
import java.util.List;

@Service
public class AbsenceService {

    private final AbsenceRepository absenceRepository;
    private final ChildAccessService childAccessService;
    private final NotificationProducer notificationProducer;

    public AbsenceService(AbsenceRepository absenceRepository, ChildAccessService childAccessService, NotificationProducer notificationProducer) {
        this.absenceRepository = absenceRepository;
        this.childAccessService = childAccessService;
        this.notificationProducer = notificationProducer;
    }

    @Transactional(readOnly = true)
    public List<AbsenceDto> absencesForChild(Long childId, LocalDate dayOfWeek) {
        childAccessService.checkChildAccess(childId);
        List<Absence> list = dayOfWeek == null
                ? absenceRepository.findByChildIdAndToDateGreaterThanEqualOrderByFromDate(childId, LocalDate.now())
                : absenceRepository.findOverlapping(childId, ScheduleService.monday(dayOfWeek), ScheduleService.monday(dayOfWeek).plusDays(6));
        return list.stream().map(AbsenceService::toDto).toList();
    }

    public AbsenceDto report(AbsenceRequest req) {
        ChildDto child = childAccessService.checkChildAccess(req.childId());

        if (req.toDate().isBefore(req.fromDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Slutdatum kan inte vara före startdatum"
            );
        }

        LocalDate today = LocalDate.now();
        if (req.fromDate().isBefore(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Det går inte att anmäla frånvaro bakåt i tiden");
        }

        LocalDate latest = req.type() == Absence.AbsenceType.SICK
                ? today.plusDays(3)
                : today.plusMonths(8);
        if (req.toDate().isAfter(latest)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Frånvaron kan anmälas till och med " + latest);
        }

        if (!absenceRepository.findOverlapping(child.id(), req.fromDate(), req.toDate()).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    child.firstName() + " är redan frånvaroanmäld under perioden"
            );
        }

        Absence saved = absenceRepository.save(new Absence(
                child.id(),
                req.fromDate(),
                req.toDate(),
                req.type(),
                req.note(),
                CurrentUser.id(),
                CurrentUser.name()
        ));

        notificationProducer.sendAbsenceReported(
                new AbsenceReportedEvent(
                        child.id(),
                        child.fullName(),
                        saved.getType().name(),
                        saved.getFromDate(),
                        saved.getToDate(),
                        CurrentUser.name(),
                        child.teacherIds()
                )
        );

        return toDto(saved);
    }

    public void delete(Long id) {
        Absence absence = absenceRepository.findById(id).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Absence not found"));
        childAccessService.checkChildAccess(absence.getChildId());
        absenceRepository.delete(absence);
    }

    public AbsenceDto update(Long id, AbsenceRequest req) {
        Absence absence = absenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Absence not found"));

        childAccessService.checkChildAccess(absence.getChildId());

        if (!absence.getChildId().equals(req.childId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change the child of an absence"
            );
        }

        if (req.toDate().isBefore(req.fromDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "To date cannot be before from date"
            );
        }

        absence.setFromDate(req.fromDate());
        absence.setToDate(req.toDate());
        absence.setType(req.type());
        absence.setNote(req.note());

        return toDto(absenceRepository.save(absence));
    }

    static AbsenceDto toDto(Absence a) {
        return new AbsenceDto(a.getId(), a.getChildId(), a.getFromDate(), a.getToDate(), a.getType().name(),
                a.getNote(), a.getReportedByName(), a.getCreatedAt());
    }
}
