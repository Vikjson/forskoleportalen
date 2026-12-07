package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scheduleservice.domain.Absence;

public interface AbsenceRepository extends JpaRepository<Absence,Long> {
}
