package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.communicationservice.domain.Announcement;
import se.yrgo.communicationservice.domain.TargetType;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findAllByOrderByCreatedAtDesc();

    @Query("""
        select a from Announcement a
        where a.targetType = :all
           or (a.targetType = :group and a.targetId in
                (select m.group.id from GroupMember m where m.userId = :userId))
        order by a.createdAt desc
        """)
    List<Announcement> findFeedForParent(@Param("userId") Long userId,
                                         @Param("all") TargetType all,
                                         @Param("group") TargetType group);
}
