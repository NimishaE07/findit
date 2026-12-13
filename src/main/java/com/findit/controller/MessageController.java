package com.findit.controller;

import com.findit.dto.MessageDTO;
import com.findit.model.Item;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.service.ItemService;
import com.findit.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MessageController {
    private final MessageService messages;
    private final UserRepository users;
    private final ItemService items;
    public MessageController(MessageService messages,UserRepository users,ItemService items){this.messages=messages;this.users=users;this.items=items;}

    @GetMapping("/messages")
    public String inbox(@AuthenticationPrincipal UserDetails principal,Model model){
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("messages",messages.inbox(user)); model.addAttribute("user",user);
        return "messages/inbox";
    }
    @GetMapping("/messages/item/{itemId}")
    public String chat(@PathVariable Long itemId,@AuthenticationPrincipal UserDetails principal,Model model){
        Item item=items.get(itemId);
        User user=users.findByEmail(principal.getUsername()).orElseThrow();
        if(item.getUser().getId().equals(user.getId())) throw new IllegalArgumentException("You cannot message yourself");
        model.addAttribute("item",item); model.addAttribute("other",item.getUser());
        model.addAttribute("messages",messages.conversation(user,item.getUser()));
        model.addAttribute("message",new MessageDTO());
        return "messages/chat";
    }
    @PostMapping("/messages/item/{itemId}")
    public String send(@PathVariable Long itemId,@Valid @ModelAttribute("message") MessageDTO dto,
                       BindingResult result,@AuthenticationPrincipal UserDetails principal,Model model,RedirectAttributes redirect){
        Item item=items.get(itemId); User sender=users.findByEmail(principal.getUsername()).orElseThrow();
        if(result.hasErrors()){model.addAttribute("item",item);model.addAttribute("other",item.getUser());model.addAttribute("messages",messages.conversation(sender,item.getUser()));return "messages/chat";}
        messages.send(sender,item.getUser(),item,dto.getMessage());
        redirect.addFlashAttribute("success","Message sent.");
        return "redirect:/messages/item/"+itemId;
    }
}
