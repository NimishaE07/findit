package com.findit.controller;

import com.findit.dto.ItemDTO;
import com.findit.model.Item;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.ItemService;
import com.findit.service.OwnershipClaimService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ItemController {
    private final ItemService items;
    private final UserRepository users;
    private final OwnershipClaimService claims;
    public ItemController(ItemService items, UserRepository users, OwnershipClaimService claims){
        this.items=items;this.users=users;this.claims=claims;
    }

    @GetMapping("/browse")
    public String browse(@RequestParam(required=false) String q,
                         @RequestParam(required=false) String type,
                         @RequestParam(required=false) String category,
                         @RequestParam(required=false) String city,
                         @RequestParam(required=false) Boolean urgent,
                         @RequestParam(defaultValue="newest") String sort,
                         @RequestParam(defaultValue="0") int page,
                         Model model){
        Sort ordering="urgent".equals(sort)
                ? Sort.by(Sort.Order.desc("urgent"), Sort.Order.desc("createdAt"))
                : "oldest".equals(sort) ? Sort.by("createdAt").ascending() : Sort.by("createdAt").descending();
        Page<Item> result=items.browse(q,type,category,city,urgent,sort,PageRequest.of(Math.max(page,0),9,ordering));
        model.addAttribute("items",result);
        model.addAttribute("q",q); model.addAttribute("type",type); model.addAttribute("category",category);
        model.addAttribute("city",city); model.addAttribute("sort",sort); model.addAttribute("urgent",urgent);
        return "items/browse";
    }

    @GetMapping("/items/lost/new")
    public String lostForm(Model model){if(!model.containsAttribute("item"))model.addAttribute("item",new ItemDTO());return "items/report-lost";}
    @GetMapping("/items/found/new")
    public String foundForm(Model model){if(!model.containsAttribute("item"))model.addAttribute("item",new ItemDTO());return "items/report-found";}

    @PostMapping("/items/lost")
    public String reportLost(@Valid @ModelAttribute("item") ItemDTO dto, BindingResult result,
                             @RequestParam(value="images",required=false) MultipartFile[] images,
                             @AuthenticationPrincipal UserDetails principal, RedirectAttributes redirect){
        if(result.hasErrors()) return "items/report-lost";
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        try {
            items.create(dto,"LOST",user,images);
            redirect.addFlashAttribute("success","Lost item reported successfully.");
        } catch(IllegalArgumentException ex){redirect.addFlashAttribute("error",ex.getMessage());return "redirect:/items/lost/new";}
        return "redirect:/dashboard/my-reports";
    }
    @PostMapping("/items/found")
    public String reportFound(@Valid @ModelAttribute("item") ItemDTO dto, BindingResult result,
                              @RequestParam(value="images",required=false) MultipartFile[] images,
                              @AuthenticationPrincipal UserDetails principal, RedirectAttributes redirect){
        if(result.hasErrors()) return "items/report-found";
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        try {
            items.create(dto,"FOUND",user,images);
            redirect.addFlashAttribute("success","Found item reported successfully.");
        } catch(IllegalArgumentException ex){redirect.addFlashAttribute("error",ex.getMessage());return "redirect:/items/found/new";}
        return "redirect:/dashboard/my-reports";
    }

    @GetMapping("/items/{id}")
    public String details(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails principal){
        Item item=items.get(id);
        model.addAttribute("item",item);
        model.addAttribute("owner",principal!=null && item.getUser().getEmail().equals(principal.getUsername()));
        model.addAttribute("claim",new com.findit.dto.OwnershipClaimDTO());
        model.addAttribute("hasClaim",principal!=null && claims.hasClaim(item,
                users.findByEmail(principal.getUsername()).orElseThrow()));
        return "items/item-details";
    }
    @GetMapping("/items/{id}/edit")
    public String editForm(@PathVariable Long id,@AuthenticationPrincipal UserDetails principal,Model model){
        Item item=ownedItem(id,principal); model.addAttribute("item",item); return "items/edit-item";
    }
    @PostMapping("/items/{id}/edit")
    public String edit(@PathVariable Long id,@Valid @ModelAttribute("item") ItemDTO dto,BindingResult result,
                       @AuthenticationPrincipal UserDetails principal,RedirectAttributes redirect){
        if(result.hasErrors()) return "items/edit-item";
        Item item=ownedItem(id,principal); items.updateDetails(item,dto);
        redirect.addFlashAttribute("success","Report updated.");
        return "redirect:/items/"+id;
    }
    @PostMapping("/items/{id}/status")
    public String status(@PathVariable Long id,@RequestParam String status,@AuthenticationPrincipal UserDetails principal,RedirectAttributes redirect){
        Item item=ownedItem(id,principal);
        try { items.updateStatus(item,status); }
        catch(IllegalArgumentException ex) {
            redirect.addFlashAttribute("error",ex.getMessage());
            return "redirect:/dashboard/my-reports";
        }
        redirect.addFlashAttribute("success","Item status updated to "+status+".");
        return "redirect:/dashboard/my-reports";
    }
    @PostMapping("/items/{id}/delete")
    public String delete(@PathVariable Long id,@AuthenticationPrincipal UserDetails principal,RedirectAttributes redirect){
        Item item=ownedItem(id,principal); items.delete(item);
        redirect.addFlashAttribute("success","Report deleted.");
        return "redirect:/dashboard/my-reports";
    }
    private Item ownedItem(Long id,UserDetails principal){
        Item item=items.get(id);
        if(!item.getUser().getEmail().equals(principal.getUsername())) throw new IllegalArgumentException("You are not authorized to modify this report");
        return item;
    }
}
