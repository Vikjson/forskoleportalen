package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.scheduleservice.domain.ScheduleEntry;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public interface ScheduleEntryRepository extends JpaRepository<ScheduleEntry,Long> {

    @Query("""
select e from ScheduleEntry e
join e.schedule s
where s.childId in :childIds and e.entryDate = :entryDate
""")
    List<ScheduleEntry> findForChildrenOnDate(@Param("childIds")Collection<Long> childIds, @Param("entryDate") LocalDate entryDate);
}
