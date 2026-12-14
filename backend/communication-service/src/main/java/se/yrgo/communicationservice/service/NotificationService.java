package se.yrgo.communicationservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.data.NotificationRepository;
import se.yrgo.communicationservice.domain.Notification;
import se.yrgo.communicationservice.dto.NotificationDto;
import se.yrgo.communicationservice.security.CurrentUser;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    // ---------- För den inloggade användaren (anropas från controllern) ----------

    @Transactional(readOnly = true)
    public List<NotificationDto> findMine() {
        return repository.findByUserIdOrderByCreatedAtDesc(CurrentUser.id()).stream()
                .map(NotificationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return repository.countByUserIdAndReadFalse(CurrentUser.id());
    }

    public NotificationDto markRead(Long id) {
        Notification notification = repository.findById(id)
                .filter(n -> n.getUserId().equals(CurrentUser.id()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notisen finns inte"));
        notification.markAsRead();
        return NotificationDto.from(notification);
    }

    public void markAllRead() {
        repository.findByUserIdAndReadFalse(CurrentUser.id())
                .forEach(Notification::markAsRead);
    }

    // ---------- För andra delar av tjänsten (t.ex. BlogService) ----------

    /** Skapar samma notis till flera användare – en rad per användare. */
    public void notifyUsers(List<Long> userIds, String title, String message, String link) {
        if (userIds == null || userIds.isEmpty()) return;
        List<Notification> notifications = userIds.stream()
                .distinct()
                .map(userId -> new Notification(userId, title, message, link))
                .toList();
        repository.saveAll(notifications);
    }
}