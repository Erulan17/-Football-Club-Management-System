package com.footballclub.controller.admin;

import com.footballclub.dto.LineupForm;
import com.footballclub.dto.MatchForm;
import com.footballclub.dto.ScoreForm;
import com.footballclub.entity.Match;
import com.footballclub.entity.MatchPlayer;
import com.footballclub.entity.MatchStatus;
import com.footballclub.exception.FootballClubException;
import com.footballclub.mapper.MatchMapper;
import com.footballclub.service.MatchService;
import com.footballclub.service.StadiumService;
import com.footballclub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Admin match management: CRUD, score/status and line-ups. */
@Controller
@RequestMapping("/admin/matches")
public class AdminMatchController {

    private static final int PAGE_SIZE = 10;

    private final MatchService matchService;
    private final TeamService teamService;
    private final StadiumService stadiumService;

    public AdminMatchController(MatchService matchService, TeamService teamService, StadiumService stadiumService) {
        this.matchService = matchService;
        this.teamService = teamService;
        this.stadiumService = stadiumService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) MatchStatus status,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("matches", matchService.findPage(status, page, PAGE_SIZE));
        model.addAttribute("statuses", MatchStatus.values());
        model.addAttribute("status", status);
        return "admin/matches/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        MatchForm form = new MatchForm();
        form.setMatchDate(LocalDateTime.now().plusDays(7).truncatedTo(ChronoUnit.HOURS).withHour(19));
        return showForm(form, model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") MatchForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            Match match = matchService.create(form);
            redirect.addFlashAttribute("success", "Match " + match.getHomeTeam().getName() + " vs "
                    + match.getAwayTeam().getName() + " was created");
            return "redirect:/admin/matches";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    /** Edit page: match form + line-up management. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(MatchMapper.toForm(matchService.findById(id)), model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") MatchForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            matchService.update(id, form);
            redirect.addFlashAttribute("success", "Match was updated");
            return "redirect:/admin/matches/" + id + "/edit";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    /** Quick score + status update from the list. */
    @PostMapping("/{id}/result")
    public String updateResult(@PathVariable Long id, @Valid @ModelAttribute ScoreForm scoreForm,
                               BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Enter a valid score (0 or more goals for each team)");
            return "redirect:/admin/matches";
        }
        try {
            Match match = matchService.updateResult(id, scoreForm.getStatus(), scoreForm.getHomeGoals(),
                    scoreForm.getAwayGoals());
            redirect.addFlashAttribute("success", "Score saved: " + match.getHomeTeam().getName() + " "
                    + match.getResultLabel() + " " + match.getAwayTeam().getName());
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/matches";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam MatchStatus status, RedirectAttributes redirect) {
        try {
            matchService.changeStatus(id, status);
            redirect.addFlashAttribute("success", "Status changed to " + status.getDisplayName());
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/matches";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            matchService.delete(id);
            redirect.addFlashAttribute("success", "Match was deleted");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/matches";
    }

    // ---------------- line-up ----------------

    @PostMapping("/{id}/lineup")
    public String addToLineup(@PathVariable Long id, @Valid @ModelAttribute LineupForm lineupForm,
                              BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", result.getFieldErrors().get(0).getDefaultMessage());
        } else {
            try {
                matchService.addToLineup(id, lineupForm);
                redirect.addFlashAttribute("success", "Player added to the line-up");
            } catch (FootballClubException e) {
                redirect.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/admin/matches/" + id + "/edit#lineup";
    }

    @PostMapping("/{id}/lineup/{entryId}/delete")
    public String removeFromLineup(@PathVariable Long id, @PathVariable Long entryId, RedirectAttributes redirect) {
        matchService.removeFromLineup(id, entryId);
        redirect.addFlashAttribute("success", "Player removed from the line-up");
        return "redirect:/admin/matches/" + id + "/edit#lineup";
    }

    private String showForm(MatchForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("stadiums", stadiumService.findAll());
        model.addAttribute("statuses", MatchStatus.values());
        if (form.getId() != null) {
            Match match = matchService.findById(form.getId());
            model.addAttribute("match", match);
            Map<String, List<MatchPlayer>> lineupSides = new LinkedHashMap<>();
            lineupSides.put(match.getHomeTeam().getName(), match.getLineupOf(match.getHomeTeam()));
            lineupSides.put(match.getAwayTeam().getName(), match.getLineupOf(match.getAwayTeam()));
            model.addAttribute("lineupSides", lineupSides);
            model.addAttribute("candidates", matchService.findLineupCandidates(form.getId()));
            model.addAttribute("lineupForm", new LineupForm());
        }
        return "admin/matches/form";
    }
}
