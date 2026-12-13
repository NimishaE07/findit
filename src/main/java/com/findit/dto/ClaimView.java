package com.findit.dto;

import com.findit.model.OwnershipClaim;

public class ClaimView {
    private final OwnershipClaim claim;
    private final boolean reviewable;

    public ClaimView(OwnershipClaim claim, boolean reviewable) {
        this.claim = claim;
        this.reviewable = reviewable;
    }
    public OwnershipClaim getClaim() { return claim; }
    public boolean isReviewable() { return reviewable; }
}
