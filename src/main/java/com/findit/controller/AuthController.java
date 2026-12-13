package com.findit.controller;

import com.findit.dto.RegistrationDTO;
import com.findit.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService users;
    public AuthController(UserService users){this.users=users;}

    @GetMapping("/register")
    public String registerForm(Model model){
        if(!model.containsAttribute("registration")) model.addAttribute("registration",new RegistrationDTO());
        return "register";
    }
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegistrationDTO dto,
                           BindingResult result, RedirectAttributes redirect){
        if(result.hasErrors()) return "register";
        try { users.register(dto); }
        catch(IllegalArgumentException ex){
            redirect.addFlashAttribute("error",ex.getMessage());
            redirect.addFlashAttribute("registration",dto);
            return "redirect:/register";
        }
        redirect.addFlashAttribute("success","Registration successful. Please sign in.");
        return "redirect:/login";
    }
    @GetMapping("/login")
    public String login(){ return "login"; }
    @GetMapping("/forgot-password")
    public String forgotPassword(){ return "forgot-password"; }
}
