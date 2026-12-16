package se.yrgo.communicationservice.messaging;

import java.time.LocalDate;
import java.util.List;

public record AbsenceReportedEvent(Long childId, String childName, String type,
                                   LocalDate fromDate, LocalDate toDate,
                                   String reportedByName, List<Long> recipientIds) {
}