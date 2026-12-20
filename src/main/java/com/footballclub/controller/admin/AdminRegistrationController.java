package com.footballclub.controller.admin;

import com.footballclub.dto.ApprovalForm;
import com.footballclub.entity.RegistrationRequest;
import com.footballclub.entity.RegistrationStatus;
import com.footballclub.exception.FootballClubException;
import com.footballclub.service.RegistrationService;
import com.footballclub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin review of registration requests: approve (creates a player) or reject. */
@Controller
@RequestMapping("/admin/registrations")
public class AdminRegistrationController {

    private final RegistrationService registrationService;
    private final TeamService teamService;

    public AdminRegistrationController(RegistrationService registrationService, TeamService teamService) {
        this.registrationService = registrationService;
        this.teamService = teamService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) RegistrationStatus status, Model model) {
        model.addAttribute("requests", registrationService.findByStatus(status));
        model.addAttribute("statuses", RegistrationStatus.values());
        model.addAttribute("status", status);
        return "admin/registrations/list";
    }

    @GetMapping("/{id}")
    public String review(@PathVariable Long id, Model model) {
        return showReview(id, new ApprovalForm(), model);
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, @Valid @ModelAttribute("approval") ApprovalForm form,
                          BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showReview(id, form, model);
        }
        try {
            RegistrationRequest request = registrationService.approve(id, form);
            redirect.addFlashAttribute("success", "Request approved - player " + request.getFullName() + " was created");
            return "redirect:/admin/registrations";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showReview(id, form, model);
        }
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String note,
                         RedirectAttributes redirect) {
        try {
            RegistrationRequest request = registrationService.reject(id, note);
            redirect.addFlashAttribute("success", "Request of " + request.getFullName() + " was rejected");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    private String showReview(Long id, ApprovalForm form, Model model) {
        model.addAttribute("registration", registrationService.findById(id));
        model.addAttribute("approval", form);
        model.addAttribute("teams", teamService.findAll());
        return "admin/registrations/review";
    }
}
