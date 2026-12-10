package se.yrgo.scheduleservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class ScheduleEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false)
    private LocalTime dropOffTime;

    @Column(nullable = false)
    private LocalTime pickUpTime;

    @Column(length = 500)
    private String note;

    public ScheduleEntry() {
    }

    public ScheduleEntry(Long id, Schedule schedule, LocalDate entryDate, LocalTime dropOffTime, LocalTime pickUpTime, String note) {
        this.id = id;
        this.schedule = schedule;
        this.entryDate = entryDate;
        this.dropOffTime = dropOffTime;
        this.pickUpTime = pickUpTime;
        this.note = note;
    }

    public ScheduleEntry(
            LocalDate entryDate,
            LocalTime dropOffTime,
            LocalTime pickUpTime,
            String note
    ) {
        this.entryDate = entryDate;
        this.dropOffTime = dropOffTime;
        this.pickUpTime = pickUpTime;
        this.note = note;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public LocalTime getDropOffTime() {
        return dropOffTime;
    }

    public void setDropOffTime(LocalTime dropOffTime) {
        this.dropOffTime = dropOffTime;
    }

    public LocalTime getPickUpTime() {
        return pickUpTime;
    }

    public void setPickUpTime(LocalTime pickUpTime) {
        this.pickUpTime = pickUpTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
