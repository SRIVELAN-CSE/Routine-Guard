package com.routineguard.controller;

import com.routineguard.dto.LoginDto;
import com.routineguard.dto.UserRegistrationDto;
import com.routineguard.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping
@SessionAttributes({"userId", "adminId"})
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid UserRegistrationDto userRegistrationDto,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            authService.registerUser(userRegistrationDto);
            redirectAttributes.addFlashAttribute("message", "Registration successful. Please log in.");
            redirectAttributes.addFlashAttribute("messageType", "success");
            return "redirect:/login";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("loginDto", new LoginDto());
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid LoginDto loginDto,
                        BindingResult bindingResult,
                        HttpSession session,
                        Model model) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        return authService.authenticateUser(loginDto)
                .<String>map(user -> {
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("userName", user.getFullName());
                    session.removeAttribute("adminId");
                    return "redirect:/dashboard";
                })
                .orElseGet(() -> authService.authenticateAdmin(loginDto)
                        .<String>map(admin -> {
                            session.setAttribute("adminId", admin.getId());
                            session.setAttribute("adminName", admin.getFullName());
                            session.removeAttribute("userId");
                            return "redirect:/admin/dashboard";
                        })
                        .orElseGet(() -> {
                            model.addAttribute("error", "Invalid credentials");
                            return "login";
                        }));
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
