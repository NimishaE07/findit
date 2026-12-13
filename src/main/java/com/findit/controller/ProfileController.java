package com.findit.controller;

import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.UserService;
import com.findit.service.TrustService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dashboard")
public class ProfileController {
    private final UserRepository users;
    private final UserService userService;
    private final TrustService trust;
    public ProfileController(UserRepository users,UserService userService,TrustService trust){
        this.users=users;this.userService=userService;this.trust=trust;
    }
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails principal,Model model){
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("user",user);
        model.addAttribute("badges",trust.badges(user));
        return "dashboard/profile";
    }
    @PostMapping("/profile")
    public String update(@AuthenticationPrincipal UserDetails principal,@RequestParam String fullName,
                         @RequestParam String phone,RedirectAttributes redirect){
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        userService.updateProfile(user,fullName,phone);
        redirect.addFlashAttribute("success","Profile updated.");
        return "redirect:/dashboard/profile";
    }
    @PostMapping("/profile/password")
    public String password(@AuthenticationPrincipal UserDetails principal,@RequestParam String currentPassword,
                           @RequestParam String newPassword,@RequestParam String confirmPassword,RedirectAttributes redirect){
        if(!newPassword.equals(confirmPassword)){redirect.addFlashAttribute("error","New passwords do not match.");return "redirect:/dashboard/profile";}
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        try{userService.changePassword(user,currentPassword,newPassword);redirect.addFlashAttribute("success","Password changed.");}
        catch(IllegalArgumentException ex){redirect.addFlashAttribute("error",ex.getMessage());}
        return "redirect:/dashboard/profile";
    }
}
