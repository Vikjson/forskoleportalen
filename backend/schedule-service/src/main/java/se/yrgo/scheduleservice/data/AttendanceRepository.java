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

    Optional<ChildAttendance> findByChildIdAndAttendanceDate(
            Long childId,
            LocalDate attendanceDate
    );

    List<ChildAttendance> findTop30ByChildIdOrderByAttendanceDateDesc(Long childId);

    @Query("""
            SELECT a FROM ChildAttendance a
            WHERE a.childId IN :childIds
            AND a.attendanceDate = :attendanceDate
            """)
    List<ChildAttendance> findForChildrenOnDate(
            @Param("childIds") Collection<Long> childIds,
            @Param("attendanceDate") LocalDate attendanceDate
    );

    @Modifying
    @Query("DELETE FROM ChildAttendance a WHERE a.childId = :childId")
    void deleteByChildId(@Param("childId") Long childId);
}