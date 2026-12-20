package com.footballclub.controller.admin;

import com.footballclub.dto.TeamForm;
import com.footballclub.entity.Team;
import com.footballclub.exception.FootballClubException;
import com.footballclub.mapper.TeamMapper;
import com.footballclub.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin team management: CRUD, coach and stadium assignment, squad view. */
@Controller
@RequestMapping("/admin/teams")
public class AdminTeamController {

    private final TeamService teamService;
    private final CoachService coachService;
    private final StadiumService stadiumService;
    private final PlayerService playerService;
    private final MatchService matchService;

    public AdminTeamController(TeamService teamService, CoachService coachService, StadiumService stadiumService,
                               PlayerService playerService, MatchService matchService) {
        this.teamService = teamService;
        this.coachService = coachService;
        this.stadiumService = stadiumService;
        this.playerService = playerService;
        this.matchService = matchService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("teams", teamService.search(q));
        model.addAttribute("q", q);
        return "admin/teams/list";
    }

    /** Squad view: players, coach, stadium, free agents that can be added. */
    @GetMapping("/{id}")
    public String squad(@PathVariable Long id, Model model) {
        Team team = teamService.findById(id);
        model.addAttribute("team", team);
        model.addAttribute("players", playerService.findByTeam(id));
        model.addAttribute("freeAgents", playerService.findFreeAgents());
        model.addAttribute("coaches", coachService.findAll());
        model.addAttribute("matches", matchService.findByTeam(id));
        return "admin/teams/squad";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(new TeamForm(), model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TeamForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            Team team = teamService.create(form);
            redirect.addFlashAttribute("success", team.getName() + " was created");
            return "redirect:/admin/teams";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(TeamMapper.toForm(teamService.findById(id)), model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") TeamForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            Team team = teamService.update(id, form);
            redirect.addFlashAttribute("success", team.getName() + " was updated");
            return "redirect:/admin/teams";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    @PostMapping("/{id}/coach")
    public String assignCoach(@PathVariable Long id, @RequestParam(required = false) Long coachId,
                              RedirectAttributes redirect) {
        try {
            Team team = teamService.assignCoach(id, coachId);
            redirect.addFlashAttribute("success", team.getCoach() != null
                    ? team.getCoach().getFullName() + " is now the coach of " + team.getName()
                    : team.getName() + " has no coach now");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/teams/" + id;
    }

    /** Signs a free agent for this team (no transfer fee). */
    @PostMapping("/{id}/players")
    public String addPlayer(@PathVariable Long id, @RequestParam Long playerId, RedirectAttributes redirect) {
        try {
            var player = playerService.assignToTeam(playerId, id);
            redirect.addFlashAttribute("success", player.getFullName() + " joined " + player.getTeam().getName());
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/teams/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String name = teamService.findById(id).getName();
            teamService.delete(id);
            redirect.addFlashAttribute("success", name + " was deleted");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    private String showForm(TeamForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("coaches", coachService.findAll());
        model.addAttribute("stadiums", stadiumService.findAll());
        return "admin/teams/form";
    }
}
