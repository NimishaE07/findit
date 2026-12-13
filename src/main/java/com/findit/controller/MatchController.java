package com.findit.controller;

import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.PotentialMatchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MatchController {
    private final PotentialMatchService matches;
    private final UserRepository users;
    public MatchController(PotentialMatchService matches, UserRepository users) {
        this.matches = matches;
        this.users = users;
    }
    @GetMapping("/dashboard/matches")
    public String potentialMatches(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = users.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("matches", matches.forUser(user));
        return "dashboard/matches";
    }
}
