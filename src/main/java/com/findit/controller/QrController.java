package com.findit.controller;

import com.findit.model.Item;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.ItemService;
import com.findit.service.QrCodeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.concurrent.TimeUnit;

@Controller
public class QrController {
    private final ItemService items;
    private final UserRepository users;
    private final QrCodeService qrCodes;
    public QrController(ItemService items, UserRepository users, QrCodeService qrCodes) {
        this.items = items;
        this.users = users;
        this.qrCodes = qrCodes;
    }

    @GetMapping("/items/{id}/qr")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        Item item = ownedItem(id, principal);
        if (item.getQrToken() == null) throw new IllegalArgumentException("The recovery QR has been revoked");
        String recoveryUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/recovery/{token}").buildAndExpand(item.getQrToken()).toUriString();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(0, TimeUnit.SECONDS).noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"findit-item-" + id + "-qr.png\"")
                .body(qrCodes.png(recoveryUrl));
    }

    @GetMapping("/recovery/{token}")
    public String contact(@PathVariable String token, Model model) {
        if (!token.matches("[a-f0-9]{32}")) {
            throw new IllegalArgumentException("This recovery QR code is invalid or has been revoked");
        }
        Item item = items.findByQrToken(token);
        model.addAttribute("item", item);
        return "items/qr-contact";
    }

    @PostMapping("/items/{id}/qr/regenerate")
    public String regenerate(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                             RedirectAttributes redirect) {
        Item item = ownedItem(id, principal);
        items.regenerateQr(item);
        redirect.addFlashAttribute("success", "A new recovery QR code is ready to download.");
        return "redirect:/items/" + id;
    }

    @PostMapping("/items/{id}/qr/revoke")
    public String revoke(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirect) {
        Item item = ownedItem(id, principal);
        items.revokeQr(item);
        redirect.addFlashAttribute("success", "The recovery QR code has been revoked.");
        return "redirect:/items/" + id;
    }

    private Item ownedItem(Long id, UserDetails principal) {
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Sign in required");
        Item item = items.get(id);
        User owner = users.findByEmail(principal.getUsername()).orElseThrow();
        if (!item.getUser().getId().equals(owner.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only the report owner can manage its QR code");
        }
        return item;
    }
}
