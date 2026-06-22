package com.routineguard.controller;

import com.routineguard.dto.SafetyCheckResponseDto;
import com.routineguard.service.SafetyCheckService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/safety-checks")
public class SafetyCheckController {

    private final SafetyCheckService safetyCheckService;

    public SafetyCheckController(SafetyCheckService safetyCheckService) {
        this.safetyCheckService = safetyCheckService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("safetyChecks", safetyCheckService.getSafetyChecksByUser(userId));
        model.addAttribute("safetyCheckResponseDto", new SafetyCheckResponseDto());
        return "safety-check";
    }

    @PostMapping("/{id}/respond")
    public String respond(@PathVariable Long id,
                          HttpSession session,
                          @Valid @ModelAttribute("safetyCheckResponseDto") SafetyCheckResponseDto safetyCheckResponseDto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "safety-check";
        }
        safetyCheckResponseDto.setSafetyCheckId(id);
        safetyCheckService.respondToSafetyCheck(id, safetyCheckResponseDto.getResponse());
        redirectAttributes.addFlashAttribute("message", "Safety check updated successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/safety-checks";
    }
}
