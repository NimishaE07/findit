package com.findit.service;

import com.findit.dto.ClaimView;
import com.findit.model.Item;
import com.findit.model.OwnershipClaim;
import com.findit.model.User;
import com.findit.repository.ItemRepository;
import com.findit.repository.OwnershipClaimRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OwnershipClaimService {
    private final OwnershipClaimRepository claims;
    private final ItemRepository items;
    private final NotificationService notifications;
    private final TrustService trust;

    public OwnershipClaimService(OwnershipClaimRepository claims, ItemRepository items,
                                 NotificationService notifications, TrustService trust) {
        this.claims = claims;
        this.items = items;
        this.notifications = notifications;
        this.trust = trust;
    }

    public OwnershipClaim submit(Item item, User claimant, String details) {
        if (!"FOUND".equals(item.getReportType()) || !"FOUND".equals(item.getItemStatus())) {
            throw new IllegalArgumentException("Only an active found-item report can receive an ownership claim");
        }
        if (item.getUser().getId().equals(claimant.getId())) {
            throw new IllegalArgumentException("You cannot claim your own found-item report");
        }
        if (claims.existsByItemIdAndClaimantId(item.getId(), claimant.getId())) {
            throw new IllegalArgumentException("You have already submitted a claim for this item");
        }
        if (details == null || details.trim().length() < 15 || details.trim().length() > 1500) {
            throw new IllegalArgumentException("Ownership verification details must be between 15 and 1500 characters");
        }
        OwnershipClaim claim = new OwnershipClaim();
        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setOwnershipDetails(details.trim());
        OwnershipClaim saved = claims.save(claim);
        notifications.create(item.getUser(), "Ownership claim received",
                "Someone submitted a claim for your found-item report. Review the verification details.", "/dashboard/claims");
        return saved;
    }

    public void review(OwnershipClaim claim, User reviewer, String decision) {
        OwnershipClaim managed = claims.findById(claim.getId())
                .orElseThrow(() -> new IllegalArgumentException("Claim not found"));
        if (!managed.getItem().getUser().getId().equals(reviewer.getId())) {
            throw new IllegalArgumentException("Only the finder who reported this item can review its claim");
        }
        if (!"PENDING".equals(managed.getStatus())) throw new IllegalArgumentException("This claim has already been reviewed");
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new IllegalArgumentException("Invalid claim decision");
        }
        if ("APPROVED".equals(decision) && !"FOUND".equals(managed.getItem().getItemStatus())) {
            throw new IllegalArgumentException("Another claim has already reserved this item");
        }
        managed.setStatus(decision);
        managed.setReviewedAt(LocalDateTime.now());
        if ("APPROVED".equals(decision)) {
            managed.getItem().setItemStatus("CLAIMED");
            items.save(managed.getItem());
            notifications.create(managed.getClaimant(), "Claim approved",
                    "The finder approved your ownership claim. Confirm recovery after collecting the item.", "/dashboard/claims");
        } else {
            if ("CLAIMED".equals(managed.getItem().getItemStatus())
                    && claims.countByItemIdAndStatus(managed.getItem().getId(), "APPROVED") == 0) {
                managed.getItem().setItemStatus("FOUND");
                items.save(managed.getItem());
            }
            notifications.create(managed.getClaimant(), "Claim update",
                    "The finder could not verify your ownership claim.", "/dashboard/claims");
        }
        claims.save(managed);
    }

    public void confirmReturned(OwnershipClaim claim, User confirmer) {
        OwnershipClaim managed = claims.findById(claim.getId())
                .orElseThrow(() -> new IllegalArgumentException("Claim not found"));
        if (!"APPROVED".equals(managed.getStatus())) throw new IllegalArgumentException("Only an approved claim can be confirmed");
        if ("RETURNED".equals(managed.getItem().getItemStatus())) throw new IllegalArgumentException("This item has already been marked returned");
        if (confirmer.getId().equals(managed.getClaimant().getId())) {
            managed.setClaimantConfirmed(true);
        } else if (confirmer.getId().equals(managed.getItem().getUser().getId())) {
            managed.setFinderConfirmed(true);
        } else {
            throw new IllegalArgumentException("Only the claimant or the finder can confirm recovery");
        }
        if (managed.isClaimantConfirmed() && managed.isFinderConfirmed()) {
            managed.setStatus("RETURNED");
            managed.setReturnedAt(LocalDateTime.now());
            managed.getItem().setItemStatus("RETURNED");
            items.save(managed.getItem());
            trust.awardOnce(managed.getClaimant(), "VERIFIED_RETURN", managed.getId(), 20);
            trust.awardOnce(managed.getItem().getUser(), "VERIFIED_RETURN", managed.getId(), 20);
            notifications.create(managed.getClaimant(), "Item returned",
                    "Both parties confirmed recovery. You earned 20 trust points.", "/dashboard/profile");
            notifications.create(managed.getItem().getUser(), "Item returned",
                    "Both parties confirmed recovery. You earned 20 trust points.", "/dashboard/profile");
        } else {
            User other = confirmer.getId().equals(managed.getClaimant().getId())
                    ? managed.getItem().getUser() : managed.getClaimant();
            notifications.create(other, "Recovery confirmation needed",
                    "The other party confirmed recovery. Confirm once the item has been returned.", "/dashboard/claims");
        }
        claims.save(managed);
    }

    public List<ClaimView> forDashboard(User user) {
        List<ClaimView> result = new ArrayList<>();
        for (OwnershipClaim claim : claims.findByClaimantIdOrderByCreatedAtDesc(user.getId())) {
            result.add(new ClaimView(claim, false));
        }
        for (Item item : items.findByUserIdOrderByCreatedAtDesc(user.getId())) {
            for (OwnershipClaim claim : claims.findByItemIdOrderByCreatedAtDesc(item.getId())) {
                if (!claim.getClaimant().getId().equals(user.getId())) result.add(new ClaimView(claim, true));
            }
        }
        result.sort((left, right) -> right.getClaim().getCreatedAt().compareTo(left.getClaim().getCreatedAt()));
        return result;
    }

    public OwnershipClaim get(Long id) {
        return claims.findById(id).orElseThrow(() -> new IllegalArgumentException("Claim not found"));
    }

    public boolean hasClaim(Item item, User claimant) {
        return claims.existsByItemIdAndClaimantId(item.getId(), claimant.getId());
    }
}
