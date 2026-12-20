package com.footballclub.controller.admin;

import com.footballclub.dto.CoachForm;
import com.footballclub.entity.Coach;
import com.footballclub.exception.FootballClubException;
import com.footballclub.service.CoachService;
import com.footballclub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin coach management: add, edit, assign to a team, remove. */
@Controller
@RequestMapping("/admin/coaches")
public class AdminCoachController {

    private final CoachService coachService;
    private final TeamService teamService;

    public AdminCoachController(CoachService coachService, TeamService teamService) {
        this.coachService = coachService;
        this.teamService = teamService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("coaches", coachService.search(q));
        model.addAttribute("q", q);
        return "admin/coaches/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(new CoachForm(), model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CoachForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            Coach coach = coachService.create(form);
            redirect.addFlashAttribute("success", coach.getFullName() + " was added");
            return "redirect:/admin/coaches";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Coach coach = coachService.findById(id);
        CoachForm form = new CoachForm();
        form.setId(coach.getId());
        form.setFullName(coach.getFullName());
        form.setNationality(coach.getNationality());
        form.setExperienceYears(coach.getExperienceYears());
        form.setPreferredFormation(coach.getPreferredFormation());
        form.setTeamId(coach.getTeam() != null ? coach.getTeam().getId() : null);
        return showForm(form, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") CoachForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            Coach coach = coachService.update(id, form);
            redirect.addFlashAttribute("success", coach.getFullName() + " was updated");
            return "redirect:/admin/coaches";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    @PostMapping("/{id}/unassign")
    public String unassign(@PathVariable Long id, RedirectAttributes redirect) {
        coachService.unassign(id);
        redirect.addFlashAttribute("success", coachService.findById(id).getFullName() + " was removed from his team");
        return "redirect:/admin/coaches";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String name = coachService.findById(id).getFullName();
            coachService.delete(id);
            redirect.addFlashAttribute("success", name + " was deleted");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/coaches";
    }

    private String showForm(CoachForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("teams", teamService.findAll());
        return "admin/coaches/form";
    }
}
