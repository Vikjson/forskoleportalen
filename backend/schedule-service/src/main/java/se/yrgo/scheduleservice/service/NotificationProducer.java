package se.yrgo.scheduleservice.service;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import se.yrgo.scheduleservice.messaging.AbsenceReportedEvent;
import se.yrgo.scheduleservice.messaging.ScheduleUpdatedEvent;

@Service
public class NotificationProducer {

    private final JmsTemplate jmsTemplate;
    private final JsonMapper jsonMapper;

    public NotificationProducer(
            JmsTemplate jmsTemplate,
            JsonMapper jsonMapper) {
        this.jmsTemplate = jmsTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void sendAbsenceReported(AbsenceReportedEvent event) {
        String json = jsonMapper.writeValueAsString(event);
        jmsTemplate.convertAndSend("absence.reported", json);
    }

    public void sendScheduleUpdated(ScheduleUpdatedEvent event) {
        String json = jsonMapper.writeValueAsString(event);
        jmsTemplate.convertAndSend("schedule.updated", json);
    }
}