package com.findit.repository;

import com.findit.model.Item;
import com.findit.model.OwnershipClaim;
import com.findit.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface OwnershipClaimRepository extends MongoRepository<OwnershipClaim, Long> {
    boolean existsByItemIdAndClaimantId(Long itemId, Long claimantId);
    long countByItemIdAndStatus(Long itemId, String status);
    List<OwnershipClaim> findByItemIdOrderByCreatedAtDesc(Long itemId);
    List<OwnershipClaim> findByClaimantIdOrderByCreatedAtDesc(Long claimantId);
}
