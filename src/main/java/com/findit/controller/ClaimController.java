package com.findit.controller;

import com.findit.dto.OwnershipClaimDTO;
import com.findit.model.Item;
import com.findit.model.OwnershipClaim;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.ItemService;
import com.findit.service.OwnershipClaimService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClaimController {
    private final OwnershipClaimService claims;
    private final ItemService items;
    private final UserRepository users;
    public ClaimController(OwnershipClaimService claims, ItemService items, UserRepository users) {
        this.claims = claims;
        this.items = items;
        this.users = users;
    }

    @GetMapping("/dashboard/claims")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = currentUser(principal);
        model.addAttribute("claimViews", claims.forDashboard(user));
        model.addAttribute("currentUserId", user.getId());
        return "dashboard/claims";
    }

    @PostMapping("/items/{itemId}/claims")
    public String submit(@PathVariable Long itemId, @Valid @ModelAttribute("claim") OwnershipClaimDTO dto,
                         BindingResult result, @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/items/" + itemId;
        }
        try {
            claims.submit(items.get(itemId), currentUser(principal), dto.getOwnershipDetails());
            redirect.addFlashAttribute("success", "Ownership claim sent to the finder for review.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/items/" + itemId;
    }

    @PostMapping("/claims/{claimId}/review")
    public String review(@PathVariable Long claimId, @RequestParam String decision,
                         @AuthenticationPrincipal UserDetails principal, RedirectAttributes redirect) {
        try {
            claims.review(claims.get(claimId), currentUser(principal), decision);
            redirect.addFlashAttribute("success", "Claim review saved.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/dashboard/claims";
    }

    @PostMapping("/claims/{claimId}/confirm-returned")
    public String confirmReturned(@PathVariable Long claimId, @AuthenticationPrincipal UserDetails principal,
                                  RedirectAttributes redirect) {
        try {
            claims.confirmReturned(claims.get(claimId), currentUser(principal));
            redirect.addFlashAttribute("success", "Your recovery confirmation has been recorded.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/dashboard/claims";
    }

    private User currentUser(UserDetails principal) {
        return users.findByEmail(principal.getUsername()).orElseThrow();
    }
}
