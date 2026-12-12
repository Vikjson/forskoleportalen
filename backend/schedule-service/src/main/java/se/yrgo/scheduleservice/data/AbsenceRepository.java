package se.yrgo.scheduleservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.scheduleservice.domain.Absence;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface AbsenceRepository extends JpaRepository<Absence,Long> {

    List<Absence> findByChildIdAndToDateGreaterThanEqualOrderByFromDate(Long childId, LocalDate date);

    @Query("""
            select a from Absence a
            where a.childId = :childId and a.fromDate <= :to and a.toDate >= :from
            order by a.fromDate
            """)
    List<Absence> findOverlapping(@Param("childId") Long childId,
                                  @Param("from") LocalDate from,
                                  @Param("to") LocalDate to);

    @Query("select a from Absence a where a.childId in :childIds and :date between a.fromDate and a.toDate")
    List<Absence> findForChildrenOnDate(@Param("childIds") Collection<Long> childIds,
                                        @Param("date") LocalDate date);

    @Modifying
    @Query("delete from Absence a where a.childId = :childId")
    void deleteByChildId(@Param("childId") Long childId);


}
