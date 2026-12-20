package com.footballclub.controller.admin;

import com.footballclub.dto.PlayerForm;
import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.PlayerPosition;
import com.footballclub.exception.FootballClubException;
import com.footballclub.mapper.PlayerMapper;
import com.footballclub.service.PlayerService;
import com.footballclub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * Admin player management (CRUD). Controllers only translate HTTP <-> service calls:
 * validation of input (@Valid), calling the service, choosing the next page.
 */
@Controller
@RequestMapping("/admin/players")
public class AdminPlayerController {

    private static final int PAGE_SIZE = 10;

    private final PlayerService playerService;
    private final TeamService teamService;

    public AdminPlayerController(PlayerService playerService, TeamService teamService) {
        this.playerService = playerService;
        this.teamService = teamService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) PlayerPosition position,
                       @RequestParam(required = false) Long teamId,
                       @RequestParam(defaultValue = "name") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("players", playerService.search(q, position, teamId, sort, page, PAGE_SIZE));
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("positions", PlayerPosition.values());
        model.addAttribute("q", q);
        model.addAttribute("position", position);
        model.addAttribute("teamId", teamId);
        model.addAttribute("sort", sort);
        return "admin/players/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long teamId, Model model) {
        PlayerForm form = new PlayerForm();
        form.setTeamId(teamId);
        form.setPosition(PlayerPosition.FORWARD);
        return showForm(form, model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PlayerForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            FootballPlayer player = playerService.create(form);
            redirect.addFlashAttribute("success", player.getFullName() + " was created");
            return "redirect:/admin/players";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(PlayerMapper.toForm(playerService.findById(id)), model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") PlayerForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            FootballPlayer player = playerService.update(id, form);
            redirect.addFlashAttribute("success", player.getFullName() + " was updated");
            return "redirect:/admin/players";
        } catch (FootballClubException e) {
            result.reject("business", e.getMessage());
            return showForm(form, model);
        }
    }

    /** Quick action in the list: new market value. */
    @PostMapping("/{id}/market-value")
    public String updateMarketValue(@PathVariable Long id, @RequestParam BigDecimal marketValue,
                                    RedirectAttributes redirect) {
        try {
            FootballPlayer player = playerService.updateMarketValue(id, marketValue);
            redirect.addFlashAttribute("success", "Market value of " + player.getFullName() + " is now "
                    + player.getMarketValue().stripTrailingZeros().toPlainString() + " M EUR");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/players";
    }

    /** Assign to a team without a fee, or release (teamId empty). */
    @PostMapping("/{id}/team")
    public String assignTeam(@PathVariable Long id, @RequestParam(required = false) Long teamId,
                             @RequestParam(defaultValue = "/admin/players") String returnTo,
                             RedirectAttributes redirect) {
        try {
            FootballPlayer player = playerService.assignToTeam(id, teamId);
            redirect.addFlashAttribute("success", player.getFullName()
                    + (player.getTeam() != null ? " now plays for " + player.getTeam().getName() : " is now a free agent"));
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + safeReturn(returnTo);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String name = playerService.findById(id).getFullName();
            playerService.delete(id);
            redirect.addFlashAttribute("success", name + " was deleted");
        } catch (FootballClubException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/players";
    }

    private String showForm(PlayerForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("positions", PlayerPosition.values());
        return "admin/players/form";
    }

    /** Only allow redirects inside the admin panel (prevents open-redirect attacks). */
    private String safeReturn(String returnTo) {
        return returnTo != null && returnTo.startsWith("/admin/") && !returnTo.startsWith("//")
                ? returnTo : "/admin/players";
    }
}
