package se.yrgo.scheduleservice.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//  uses uniqueConstranint to setting up a Schedule belongs to only one Child.
@Table( name = "schedules",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"child_id", "week_start_date"}
        )
)
@Entity
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "child_id", nullable = false)
    private Long childId;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;
    private Long updatedBy;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("entryDate ASC")
    private List<ScheduleEntry> scheduleEntries = new ArrayList<>();

    public Schedule() {
    }

    public Schedule(Long childId, LocalDate weekStart) {
        this.childId = childId;
        this.weekStartDate = weekStart;
    }

    public void addEntry(ScheduleEntry entry) {
        scheduleEntries.add(entry);
        entry.setSchedule(this);
    }

    public void removeEntry(ScheduleEntry entry) {
        scheduleEntries.remove(entry);
        entry.setSchedule(null);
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

    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    public void setWeekStartDate(LocalDate weekStart) {
        this.weekStartDate = weekStart;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updateBy) {
        this.updatedBy = updateBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updateAt) {
        this.updatedAt = updateAt;
    }

    public List<ScheduleEntry> getScheduleEntries() {
        return scheduleEntries;
    }

    public void setScheduleEntries(List<ScheduleEntry> scheduleEntries) {
        this.scheduleEntries = scheduleEntries;
    }
}
