package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "user_notifications")
@CompoundIndex(name = "notification_recipient_created", def = "{'recipientId': 1, 'createdAt': -1}")
public class Notification implements IdentifiedDocument {
    @Id
    private Long id;
    @DBRef
    private User recipient;
    private Long recipientId;
    private String title;
    private String body;
    private String link;
    private LocalDateTime createdAt = LocalDateTime.now();
    private boolean read;

    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }
    public User getRecipient() { return recipient; }
    public void setRecipient(User recipient) { this.recipient = recipient; this.recipientId = recipient.getId(); }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
