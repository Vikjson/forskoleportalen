package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scheduleservice.domain.Schedule;

public interface ScheduleRepository extends JpaRepository<Schedule,Long> {
}
