package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.communicationservice.domain.Announcement;
import se.yrgo.communicationservice.domain.TargetType;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * Alla utskick, nyast först.
     * Används för lärare och admin, som får se allt.
     */
    List<Announcement> findAllByOrderByCreatedAtDesc();

    /**
     * Utskick som en förälder får se, nyast först:
     * - till alla (ALL)
     * - till grupper där föräldern är medlem (GROUP) – hämtas via underfråga mot group_member
     * - till avdelningar där förälderns barn går (SCHOOL_GROUP) – classIds hämtas från user-service
     */
    @Query("""
        select a from Announcement a
        where a.targetType = :all
           or (a.targetType = :group and a.targetId in
                (select m.group.id from GroupMember m where m.userId = :userId))
           or (a.targetType = :schoolGroup and a.targetId in :classIds)
        order by a.createdAt desc
        """)
    List<Announcement> findFeedForParent(@Param("userId") Long userId,
                                         @Param("classIds") List<Long> classIds,
                                         @Param("all") TargetType all,
                                         @Param("group") TargetType group,
                                         @Param("schoolGroup") TargetType schoolGroup);
}