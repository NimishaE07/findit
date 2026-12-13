package com.findit.repository;

import com.findit.model.Notification;
import com.findit.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends MongoRepository<Notification, Long> {
    List<Notification> findTop10ByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    long countByRecipientIdAndReadFalse(Long recipientId);
    Optional<Notification> findByIdAndRecipientId(Long id, Long recipientId);
}
