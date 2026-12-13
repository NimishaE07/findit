package com.findit.controller;

import com.findit.model.Item;
import com.findit.repository.ItemRepository;
import com.findit.repository.ReportRepository;
import com.findit.repository.UserRepository;
import com.findit.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService admin;
    private final UserRepository users;
    private final ItemRepository items;
    private final ReportRepository reports;
    public AdminController(AdminService admin,UserRepository users,ItemRepository items,ReportRepository reports){this.admin=admin;this.users=users;this.items=items;this.reports=reports;}

    @GetMapping
    public String dashboard(Model model){
        model.addAttribute("userCount",admin.userCount());model.addAttribute("itemCount",admin.itemCount());
        model.addAttribute("lostCount",admin.lostCount());model.addAttribute("foundCount",admin.foundCount());
        model.addAttribute("returnedCount",admin.returnedCount());model.addAttribute("reportCount",admin.reportCount());
        return "admin/dashboard";
    }
    @GetMapping("/users")
    public String users(Model model){model.addAttribute("users",users.findAll());return "admin/users";}
    @GetMapping("/items")
    public String manageItems(Model model){model.addAttribute("items",items.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"createdAt")));return "admin/manage-items";}
    @GetMapping("/reports")
    public String reports(Model model){model.addAttribute("reports",reports.findAll());return "admin/reports";}
    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id,RedirectAttributes redirect){
        Item item=items.findById(id).orElseThrow(() -> new IllegalArgumentException("Item not found"));
        admin.deleteItem(item);redirect.addFlashAttribute("success","Listing removed.");
        return "redirect:/admin/items";
    }
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,RedirectAttributes redirect){
        try{admin.deleteUser(users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found")));redirect.addFlashAttribute("success","User removed.");}
        catch(IllegalArgumentException ex){redirect.addFlashAttribute("error",ex.getMessage());}
        return "redirect:/admin/users";
    }
}
