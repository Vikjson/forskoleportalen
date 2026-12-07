package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scheduleservice.domain.ChildAttendance;

public interface AttendanceRepository extends JpaRepository<ChildAttendance,Long> {
}
