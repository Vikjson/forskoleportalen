package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.communicationservice.domain.Announcement;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findAllByOrderByCreatedAtDesc();
}
