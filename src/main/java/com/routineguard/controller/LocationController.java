package com.routineguard.controller;

import com.routineguard.entity.LocationLog;
import com.routineguard.service.LocationLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/locations")
public class LocationController {

    private final LocationLogService locationLogService;

    public LocationController(LocationLogService locationLogService) {
        this.locationLogService = locationLogService;
    }

    @GetMapping("/new")
    public String form(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        model.addAttribute("locationLog", new LocationLog());
        return "location-form";
    }

    @PostMapping
    public String save(HttpSession session,
                       @ModelAttribute("locationLog") LocationLog locationLog,
                       RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        if (locationLog.getLogTime() == null) {
            locationLog.setLogTime(LocalDateTime.now());
        }
        locationLogService.saveLocationLog(userId, locationLog);
        redirectAttributes.addFlashAttribute("message", "Location log added successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/locations/history";
    }

    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("locationLogs", locationLogService.getLocationHistory(userId));
        return "location-history";
    }
}
