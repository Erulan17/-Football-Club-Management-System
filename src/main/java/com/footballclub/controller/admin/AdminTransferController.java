package com.footballclub.controller.admin;

import com.footballclub.dto.TransferForm;
import com.footballclub.entity.Transfer;
import com.footballclub.exception.FootballClubException;
import com.footballclub.service.PlayerService;
import com.footballclub.service.TeamService;
import com.footballclub.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Admin transfers: execute a transfer and view the transfer history. */
@Controller
@RequestMapping("/admin/transfers")
public class AdminTransferController {

    private final TransferService transferService;
    private final PlayerService playerService;
    private final TeamService teamService;

    public AdminTransferController(TransferService transferService, PlayerService playerService,
                                   TeamService teamService) {
        this.transferService = transferService;
        this.playerService = playerService;
        this.teamService = teamService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) Long playerId, Model model) {
        TransferForm form = new TransferForm();
        form.setTransferDate(LocalDate.now());
        if (playerId != null) {
            var player = playerService.findById(playerId);
            form.setPlayerId(playerId);
            form.setFromTeamId(player.getTeam() != null ? player.getTeam().getId() : null);
        }
        return showPage(form, model);
    }

    @PostMapping
    public String execute(@Valid @ModelAttribute("form") TransferForm form, BindingResult result,
                          Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showPage(form, model);
        }
        try {
            Transfer t = transferService.executeTransfer(form);
            redirect.addFlashAttribute("success", String.format("Transfer completed: %s moved to %s for %s M EUR",
                    t.getPlayer().getFullName(), t.getToTeam().getName(), t.getFee().stripTrailingZeros().toPlainString()));
            return "redirect:/admin/transfers";
        } catch (FootballClubException e) {
            // InsufficientBudgetException, InvalidTransferException, ... -> shown above the form
            result.reject("business", e.getMessage());
            return showPage(form, model);
        }
    }

    private String showPage(TransferForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("players", playerService.findAll());
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("transfers", transferService.findAll());
        return "admin/transfers/list";
    }
}
