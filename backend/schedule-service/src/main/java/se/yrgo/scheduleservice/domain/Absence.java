package se.yrgo.scheduleservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "absences")
public class Absence {
    public enum AbsenceType {
        SICK,
        DAY_OFF
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long childId;

    @Column(nullable = false)
    private LocalDate fromDate;

    @Column(nullable = false)
    private LocalDate toDate;

    @Enumerated(EnumType.STRING)
    private AbsenceType type;
    private String note;
    @CreationTimestamp
    private LocalDateTime createdAt;
    private Long reportedBy;
    private String reportedByName;


    public Absence() {
    }

    public Absence(Long childId, @NotNull LocalDate fromDate, @NotNull LocalDate toDate, @NotNull AbsenceType type, String note, Long reportedBy, String reportedByName) {
        this.childId = childId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.type = type;
        this.note = note;
        this.reportedBy = reportedBy;
        this.reportedByName = reportedByName;
    }

    public Absence(Long id, Long childId, LocalDate fromDate, LocalDate toDate, AbsenceType type, String note, LocalDateTime createdAt, Long reportedBy) {
        this.id = id;
        this.childId = childId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.type = type;
        this.note = note;
        this.createdAt = createdAt;
        this.reportedBy = reportedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public AbsenceType getType() {
        return type;
    }

    public void setType(AbsenceType type) {
        this.type = type;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(Long reportBy) {
        this.reportedBy = reportBy;
    }

    public String getReportedByName() {
        return reportedByName;
    }
}
