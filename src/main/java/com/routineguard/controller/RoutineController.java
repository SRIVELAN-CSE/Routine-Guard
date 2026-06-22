package com.routineguard.controller;

import com.routineguard.dto.RoutineDto;
import com.routineguard.entity.Routine;
import com.routineguard.service.RoutineService;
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
@RequestMapping("/routines")
public class RoutineController {

    private final RoutineService routineService;

    public RoutineController(RoutineService routineService) {
        this.routineService = routineService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("routines", routineService.getRoutinesByUser(userId));
        return "routine-list";
    }

    @GetMapping("/new")
    public String createForm(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        model.addAttribute("routineDto", new RoutineDto());
        return "routine-form";
    }

    @PostMapping
    public String create(HttpSession session,
                         @Valid @ModelAttribute("routineDto") RoutineDto routineDto,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "routine-form";
        }
        routineService.saveRoutine(userId, routineDto);
        redirectAttributes.addFlashAttribute("message", "Routine saved successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/routines";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        Routine routine = routineService.getRoutine(id);
        RoutineDto routineDto = new RoutineDto();
        routineDto.setRoutineName(routine.getRoutineName());
        routineDto.setExpectedPlace(routine.getExpectedPlace());
        routineDto.setExpectedArrivalTime(routine.getExpectedArrivalTime());
        routineDto.setDepartureTime(routine.getDepartureTime());
        routineDto.setAllowedDelayMinutes(routine.getAllowedDelayMinutes());
        model.addAttribute("routineDto", routineDto);
        model.addAttribute("routineId", id);
        return "routine-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         HttpSession session,
                         @Valid @ModelAttribute("routineDto") RoutineDto routineDto,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "routine-form";
        }
        routineService.updateRoutine(id, routineDto);
        redirectAttributes.addFlashAttribute("message", "Routine updated successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/routines";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        routineService.deleteRoutine(id);
        redirectAttributes.addFlashAttribute("message", "Routine deleted successfully");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/routines";
    }
}
