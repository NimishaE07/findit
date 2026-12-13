package com.findit.repository;

import com.findit.model.TrustEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TrustEventRepository extends MongoRepository<TrustEvent, Long> {
    boolean existsByUserIdAndEventTypeAndReferenceId(Long userId, String eventType, Long referenceId);
}
