package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "ownership_claims")
@CompoundIndex(name = "claim_item_claimant", def = "{'itemId': 1, 'claimantId': 1}", unique = true)
public class OwnershipClaim implements IdentifiedDocument {
    @Id
    private Long id;
    @DBRef
    private Item item;
    private Long itemId;
    @DBRef
    private User claimant;
    private Long claimantId;
    private String ownershipDetails;
    private String status = "PENDING";
    private boolean claimantConfirmed;
    private boolean finderConfirmed;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime reviewedAt;
    private LocalDateTime returnedAt;

    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; this.itemId = item.getId(); }
    public User getClaimant() { return claimant; }
    public void setClaimant(User claimant) { this.claimant = claimant; this.claimantId = claimant.getId(); }
    public String getOwnershipDetails() { return ownershipDetails; }
    public void setOwnershipDetails(String ownershipDetails) { this.ownershipDetails = ownershipDetails; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isClaimantConfirmed() { return claimantConfirmed; }
    public void setClaimantConfirmed(boolean claimantConfirmed) { this.claimantConfirmed = claimantConfirmed; }
    public boolean isFinderConfirmed() { return finderConfirmed; }
    public void setFinderConfirmed(boolean finderConfirmed) { this.finderConfirmed = finderConfirmed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }
}
