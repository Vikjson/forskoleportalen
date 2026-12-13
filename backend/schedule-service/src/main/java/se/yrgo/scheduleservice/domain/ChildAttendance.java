package se.yrgo.scheduleservice.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "child_attendance")
public class ChildAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long childId;

    @Column(nullable = false)
    private LocalDate attendanceDate;
    private LocalDateTime checkedInAt;
    private Long checkedInBy;
    private LocalDateTime checkedOutAt;
    private Long checkedOutBy;

    public ChildAttendance() {
    }

    public ChildAttendance(Long childId, LocalDate attendanceDate) {
        this.childId = childId;
        this.attendanceDate = attendanceDate;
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

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate date) {
        this.attendanceDate = date;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    public Long getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(Long checkInBy) {
        this.checkedInBy = checkInBy;
    }

    public LocalDateTime getCheckedOutAt() {
        return checkedOutAt;
    }

    public void setCheckedOutAt(LocalDateTime checkedOutAt) {
        this.checkedOutAt = checkedOutAt;
    }

    public Long getCheckedOutBy() {
        return checkedOutBy;
    }

    public void setCheckedOutBy(Long checkOutBy) {
        this.checkedOutBy = checkOutBy;
    }
}
