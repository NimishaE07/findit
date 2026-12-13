package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "trust_events")
@CompoundIndex(name = "trust_event_reference", def = "{'userId': 1, 'eventType': 1, 'referenceId': 1}", unique = true)
public class TrustEvent implements IdentifiedDocument {
    @Id
    private Long id;
    @DBRef
    private User user;
    private Long userId;
    private String eventType;
    private Long referenceId;
    private int points;
    private LocalDateTime createdAt = LocalDateTime.now();

    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; this.userId = user.getId(); }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
