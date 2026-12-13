package com.findit.controller;

import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {
    private final NotificationService notifications;
    private final UserRepository users;
    public NotificationController(NotificationService notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }
    @PostMapping("/notifications/{id}/read")
    public String markRead(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                           RedirectAttributes redirect) {
        User user = users.findByEmail(principal.getUsername()).orElseThrow();
        notifications.markRead(id, user);
        redirect.addFlashAttribute("success", "Notification marked as read.");
        return "redirect:/dashboard";
    }
    @PostMapping("/notifications/read-all")
    public String markAllRead(@AuthenticationPrincipal UserDetails principal, RedirectAttributes redirect) {
        User user = users.findByEmail(principal.getUsername()).orElseThrow();
        notifications.markAllRead(user);
        redirect.addFlashAttribute("success", "Notifications marked as read.");
        return "redirect:/dashboard";
    }
}
