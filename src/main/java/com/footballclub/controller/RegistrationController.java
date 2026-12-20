package com.footballclub.controller;

import com.footballclub.dto.RegistrationForm;
import com.footballclub.entity.PlayerPosition;
import com.footballclub.entity.RegistrationRequest;
import com.footballclub.exception.FootballClubException;
import com.footballclub.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Public player registration form. */
@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("form", new RegistrationForm());
        model.addAttribute("positions", PlayerPosition.values());
        return "registration/form";
    }

    @PostMapping
    public String submit(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                RegistrationRequest saved = registrationService.submit(form);
                redirect.addFlashAttribute("submittedId", saved.getId());
                redirect.addFlashAttribute("submittedName", saved.getFullName());
                redirect.addFlashAttribute("submittedEmail", saved.getEmail());
                return "redirect:/register/success";
            } catch (FootballClubException e) {
                result.reject("business", e.getMessage());
            }
        }
        model.addAttribute("positions", PlayerPosition.values());
        return "registration/form";
    }

    /** Post/Redirect/Get: refreshing this page does not submit the form twice. */
    @GetMapping("/success")
    public String success(Model model) {
        if (!model.containsAttribute("submittedId")) {
            return "redirect:/register";
        }
        return "registration/success";
    }
}
