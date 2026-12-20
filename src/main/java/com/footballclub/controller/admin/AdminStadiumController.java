package com.footballclub.controller.admin;

import com.footballclub.dto.StadiumForm;
import com.footballclub.entity.Stadium;
import com.footballclub.exception.FootballClubException;
import com.footballclub.service.StadiumService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin stadium management (used by "Manage stadium" of a team). */
@Controller
@RequestMapping("/admin/stadiums")
public class AdminStadiumController {

    private final StadiumService stadiumService;

    public AdminStadiumController(StadiumService stadiumService) {
        this.stadiumService = stadiumService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("stadiums", stadiumService.findAll());
        return "admin/stadiums/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new StadiumForm());
        return "admin/stadiums/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") StadiumForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/stadiums/form";
        }
        try {
            Stadium stadium = stadiumService.create(form);
            redirect.addFlashAttribute("success", stadium.getName() + " was created");
            return "redirect:/admin/stadiums";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return "admin/stadiums/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Stadium stadium = stadiumService.findById(id);
        StadiumForm form = new StadiumForm();
        form.setId(stadium.getId());
        form.setName(stadium.getName());
        form.setCity(stadium.getCity());
        form.setCapacity(stadium.getCapacity());
        form.setOpenedYear(stadium.getOpenedYear());
        model.addAttribute("form", form);
        return "admin/stadiums/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") StadiumForm form,
                         BindingResult result, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return "admin/stadiums/form";
        }
        try {
            Stadium stadium = stadiumService.update(id, form);
            redirect.addFlashAttribute("success", stadium.getName() + " was updated");
            return "redirect:/admin/stadiums";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return "admin/stadiums/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String name = stadiumService.findById(id).getName();
            stadiumService.delete(id);
            redirect.addFlashAttribute("success", name + " was deleted");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/stadiums";
    }
}
