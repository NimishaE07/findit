package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OwnershipClaimDTO {
    @NotBlank(message = "Describe details that verify ownership")
    @Size(min = 15, max = 1500, message = "Provide 15 to 1500 characters")
    private String ownershipDetails;

    public String getOwnershipDetails() { return ownershipDetails; }
    public void setOwnershipDetails(String ownershipDetails) { this.ownershipDetails = ownershipDetails; }
}
