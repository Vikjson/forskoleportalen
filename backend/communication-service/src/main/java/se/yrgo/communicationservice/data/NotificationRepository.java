package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.communicationservice.domain.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** Alla notiser till en användare, nyast först. */
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** Antal olästa notiser – till siffran i menyn. */
    long countByUserIdAndReadFalse(Long userId);

    /** Alla olästa notiser – för "markera alla som lästa". */
    List<Notification> findByUserIdAndReadFalse(Long userId);
}