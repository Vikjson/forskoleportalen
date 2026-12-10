package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scheduleservice.domain.Schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    Optional<Schedule> findByChildIdAndWeekStartDate(Long childId, LocalDate WeekStartDate);

    // find all schedules belonging to a child
    List<Schedule> findByChildId(Long childId);
}
