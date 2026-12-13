package com.findit.service;

import com.findit.model.TrustEvent;
import com.findit.model.User;
import com.findit.repository.TrustEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;

@Service
public class TrustService {
    private final TrustEventRepository events;
    private final MongoTemplate mongoTemplate;
    public TrustService(TrustEventRepository events, MongoTemplate mongoTemplate) {
        this.events = events;
        this.mongoTemplate = mongoTemplate;
    }

    public boolean awardOnce(User user, String eventType, Long referenceId, int points) {
        if (events.existsByUserIdAndEventTypeAndReferenceId(user.getId(), eventType, referenceId)) return false;
        TrustEvent event = new TrustEvent();
        event.setUser(user);
        event.setEventType(eventType);
        event.setReferenceId(referenceId);
        event.setPoints(points);
        try {
            events.save(event);
        } catch (DuplicateKeyException ex) {
            return false;
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(user.getId())),
                new Update().inc("trustScore", points), User.class);
        user.setTrustScore(user.getTrustScore() + points);
        return true;
    }

    public List<String> badges(User user) {
        int score = user.getTrustScore();
        if (score >= 150) return List.of("Community Star", "Trusted Helper", "Helpful Neighbor");
        if (score >= 75) return List.of("Trusted Helper", "Helpful Neighbor");
        if (score >= 20) return List.of("Helpful Neighbor");
        return List.of();
    }
}
