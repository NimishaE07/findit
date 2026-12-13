package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "reports")
public class Report implements IdentifiedDocument {
    @Id
    private Long id;
    @DBRef
    private User reporter;
    @DBRef
    private Item item;
    private String reason;
    private LocalDateTime createdAt=LocalDateTime.now();
    private String status="PENDING";
    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }
    public User getReporter() { return reporter; }
    public void setReporter(User reporter) { this.reporter=reporter; }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item=item; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason=reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status=status; }
}
