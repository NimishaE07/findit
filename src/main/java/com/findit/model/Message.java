package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "messages")
@CompoundIndex(name = "message_conversation_sent", def = "{'senderId': 1, 'receiverId': 1, 'sentAt': 1}")
public class Message implements IdentifiedDocument {
    @Id
    private Long id;
    @DBRef
    private User sender;
    private Long senderId;
    @DBRef
    private User receiver;
    private Long receiverId;
    @DBRef
    private Item item;
    private Long itemId;
    private String message;
    private LocalDateTime sentAt = LocalDateTime.now();
    private boolean isRead;
    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender=sender; this.senderId=sender.getId(); }
    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver=receiver; this.receiverId=receiver.getId(); }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item=item; this.itemId=item == null ? null : item.getId(); }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message=message; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead=read; }
}
