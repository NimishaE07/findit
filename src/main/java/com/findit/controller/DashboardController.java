package com.findit.controller;

import com.findit.model.User;
import com.findit.repository.ItemRepository;
import com.findit.repository.UserRepository;
import com.findit.service.MessageService;
import com.findit.service.NotificationService;
import com.findit.service.PotentialMatchService;
import com.findit.service.TrustService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final UserRepository users;
    private final ItemRepository items;
    private final MessageService messages;
    private final NotificationService notifications;
    private final PotentialMatchService potentialMatches;
    private final TrustService trust;
    public DashboardController(UserRepository users, ItemRepository items, MessageService messages,
                               NotificationService notifications, PotentialMatchService potentialMatches,
                               TrustService trust){
        this.users=users;this.items=items;this.messages=messages;this.notifications=notifications;
        this.potentialMatches=potentialMatches;this.trust=trust;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model){
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("user",user);
        model.addAttribute("total",items.countByUserId(user.getId()));
        model.addAttribute("lost",items.countByUserIdAndItemStatus(user.getId(),"LOST"));
        model.addAttribute("found",items.countByUserIdAndItemStatus(user.getId(),"FOUND"));
        model.addAttribute("recovered",items.countByUserIdAndItemStatus(user.getId(),"RETURNED"));
        model.addAttribute("recentItems",items.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().limit(5).toList());
        model.addAttribute("unread",messages.unread(user));
        model.addAttribute("notifications",notifications.recent(user));
        model.addAttribute("unreadNotifications",notifications.unreadCount(user));
        model.addAttribute("potentialMatches",potentialMatches.forUser(user).stream().limit(4).toList());
        model.addAttribute("trustScore",user.getTrustScore());
        model.addAttribute("badges",trust.badges(user));
        return "dashboard/dashboard";
    }

    @GetMapping("/dashboard/my-reports")
    public String reports(@AuthenticationPrincipal UserDetails principal, Model model){
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("items",items.findByUserIdOrderByCreatedAtDesc(user.getId()));
        return "dashboard/my-reports";
    }
}
