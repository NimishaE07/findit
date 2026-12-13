package com.findit.controller;

import com.findit.repository.ItemRepository;
import com.findit.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ItemRepository items;
    private final UserRepository users;
    public HomeController(ItemRepository items, UserRepository users){this.items=items;this.users=users;}
    @GetMapping("/")
    public String home(Model model){
        model.addAttribute("lostCount",items.countByReportType("LOST"));
        model.addAttribute("foundCount",items.countByReportType("FOUND"));
        model.addAttribute("returnedCount",items.countByItemStatus("RETURNED"));
        model.addAttribute("userCount",users.count());
        model.addAttribute("recentLostItems",items.findTop6ByReportTypeOrderByCreatedAtDesc("LOST"));
        model.addAttribute("recentFoundItems",items.findTop6ByReportTypeOrderByCreatedAtDesc("FOUND"));
        return "index";
    }
    @GetMapping("/how-it-works")
    public String how(){return "index";}
}
