package se.yrgo.communicationservice.messaging;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import se.yrgo.communicationservice.service.NotificationService;
import tools.jackson.databind.json.JsonMapper;

/** Receives events from schedule-service and turns them into notifications. */
@Component
public class ScheduleEventListener {

    private final JsonMapper jsonMapper;
    private final NotificationService notificationService;

    public ScheduleEventListener(JsonMapper jsonMapper, NotificationService notificationService) {
        this.jsonMapper = jsonMapper;
        this.notificationService = notificationService;
    }

    @JmsListener(destination = "absence.reported")
    public void onAbsenceReported(String json) {
        AbsenceReportedEvent event = jsonMapper.readValue(json, AbsenceReportedEvent.class);

        String title = event.childName() + ("SICK".equals(event.type()) ? " är sjukanmäld" : " är ledig");
        String period = event.fromDate().equals(event.toDate())
                ? event.fromDate().toString()
                : event.fromDate() + " – " + event.toDate();

        notificationService.notifyUsers(event.recipientIds(), title,
                period + " (anmält av " + event.reportedByName() + ")",
                "/children/" + event.childId());
    }

    @JmsListener(destination = "schedule.updated")
    public void onScheduleUpdated(String json) {
        ScheduleUpdatedEvent event = jsonMapper.readValue(json, ScheduleUpdatedEvent.class);

        notificationService.notifyUsers(event.recipientIds(),
                "Ändrat schema för " + event.childName(),
                event.updatedByName() + " har ändrat veckan från " + event.weekStart(),
                "/children/" + event.childId());
    }
}