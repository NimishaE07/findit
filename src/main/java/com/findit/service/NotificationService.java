package com.findit.service;

import com.findit.model.Notification;
import com.findit.model.User;
import com.findit.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    public Notification create(User recipient, String title, String body, String link) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setLink(link);
        return notifications.save(notification);
    }

    public List<Notification> recent(User user) {
        return notifications.findTop10ByRecipientIdOrderByCreatedAtDesc(user.getId());
    }

    public long unreadCount(User user) {
        return notifications.countByRecipientIdAndReadFalse(user.getId());
    }

    public void markRead(Long id, User owner) {
        Notification notification = notifications.findByIdAndRecipientId(id, owner.getId())
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setRead(true);
        notifications.save(notification);
    }

    public void markAllRead(User owner) {
        recent(owner).stream().filter(notification -> !notification.isRead())
                .forEach(notification -> {
                    notification.setRead(true);
                    notifications.save(notification);
                });
    }
}
