package com.routineguard.controller;

import com.routineguard.dto.TrustedContactDto;
import com.routineguard.dto.UserRegistrationDto;
import com.routineguard.entity.User;
import com.routineguard.service.AlertService;
import com.routineguard.service.LocationLogService;
import com.routineguard.service.RoutineService;
import com.routineguard.service.SafetyCheckService;
import com.routineguard.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
public class UserController {

    private final UserService userService;
    private final RoutineService routineService;
    private final LocationLogService locationLogService;
    private final SafetyCheckService safetyCheckService;
    private final AlertService alertService;

    public UserController(UserService userService,
                          RoutineService routineService,
                          LocationLogService locationLogService,
                          SafetyCheckService safetyCheckService,
                          AlertService alertService) {
        this.userService = userService;
        this.routineService = routineService;
        this.locationLogService = locationLogService;
        this.safetyCheckService = safetyCheckService;
        this.alertService = alertService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        User user = userService.getUserById(userId);
        model.addAttribute("user", user);
        model.addAttribute("trustedContacts", userService.getTrustedContacts(userId));
        model.addAttribute("routines", routineService.getRoutinesByUser(userId));
        model.addAttribute("locationLogs", locationLogService.getLocationHistory(userId));
        model.addAttribute("alerts", alertService.getAlertsForUser(userId));
        model.addAttribute("safetyChecks", safetyCheckService.getSafetyChecksByUser(userId));
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        User user = userService.getUserById(userId);
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setHomeAddress(user.getHomeAddress());
        model.addAttribute("userRegistrationDto", dto);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(HttpSession session,
                                @Valid @ModelAttribute("userRegistrationDto") UserRegistrationDto userRegistrationDto,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "profile";
        }
        userService.updateProfile(userId, userRegistrationDto);
        redirectAttributes.addFlashAttribute("message", "Profile updated successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/profile";
    }

    @GetMapping("/contacts/new")
    public String contactForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        TrustedContactDto dto = new TrustedContactDto();
        dto.setUserId(userId);
        model.addAttribute("trustedContactDto", dto);
        return "contact-form";
    }

    @PostMapping("/contacts")
    public String addContact(HttpSession session,
                             @Valid @ModelAttribute("trustedContactDto") TrustedContactDto trustedContactDto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        trustedContactDto.setUserId(userId);
        if (bindingResult.hasErrors()) {
            return "contact-form";
        }
        userService.addTrustedContact(trustedContactDto);
        redirectAttributes.addFlashAttribute("message", "Trusted contact added successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/dashboard";
    }
}
