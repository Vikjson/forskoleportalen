package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.scheduleservice.domain.ChildAttendance;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<ChildAttendance, Long> {

    Optional<ChildAttendance> findByChildIdAndDate(Long childId, LocalDate attendanceDate);

    List<ChildAttendance> findTop30ByChildIdOrderByAttendanceDateDesc(Long childId);

    @Query("select a from ChildAttendance a where a.childId in :childIds and a.attendanceDate = :entryDate")
    List<ChildAttendance> findForChildrenOnDate(@Param("childIds") Collection<Long> childIds,
                                                @Param("attendanceDate") LocalDate attendanceDate);

    @Modifying
    @Query("delete from ChildAttendance a where a.childId = :childId")
    void deleteByChildId(@Param("childId") Long childId);
}
