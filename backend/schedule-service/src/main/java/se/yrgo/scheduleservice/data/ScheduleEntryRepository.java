package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scheduleservice.domain.ScheduleEntry;

public interface ScheduleEntryRepository extends JpaRepository<ScheduleEntry,Long> {
}
