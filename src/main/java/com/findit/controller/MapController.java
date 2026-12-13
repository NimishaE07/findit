package com.findit.controller;

import com.findit.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MapController {
    private final ItemService items;
    public MapController(ItemService items) { this.items = items; }

    @GetMapping("/map")
    public String map(@RequestParam(required = false) String type,
                      @RequestParam(required = false) String category,
                      @RequestParam(required = false) String city,
                      @RequestParam(defaultValue = "false") boolean urgent,
                      Model model) {
        model.addAttribute("markers", items.mapMarkers(type, category, city, urgent));
        model.addAttribute("type", type);
        model.addAttribute("category", category);
        model.addAttribute("city", city);
        model.addAttribute("urgent", urgent);
        return "items/map";
    }
}
