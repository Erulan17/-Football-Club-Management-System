package com.footballclub.controller;

import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.PlayerPosition;
import com.footballclub.service.PlayerService;
import com.footballclub.service.TeamService;
import com.footballclub.service.TransferService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Public player pages: list with search/filter/sort/pagination, and details. */
@Controller
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;
    private final TeamService teamService;
    private final TransferService transferService;

    public PlayerController(PlayerService playerService, TeamService teamService, TransferService transferService) {
        this.playerService = playerService;
        this.teamService = teamService;
        this.transferService = transferService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) PlayerPosition position,
                       @RequestParam(required = false) Long teamId,
                       @RequestParam(defaultValue = "name") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<FootballPlayer> players = playerService.search(q, position, teamId, sort, page,
                PlayerService.DEFAULT_PAGE_SIZE);
        model.addAttribute("players", players);
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("positions", PlayerPosition.values());
        model.addAttribute("q", q);
        model.addAttribute("position", position);
        model.addAttribute("teamId", teamId);
        model.addAttribute("sort", sort);
        return "players/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        FootballPlayer player = playerService.findById(id);
        var appearances = playerService.findAppearances(id);
        model.addAttribute("player", player);
        model.addAttribute("transfers", transferService.findByPlayer(id));
        model.addAttribute("appearances", appearances);
        model.addAttribute("scorePerMatch", player.calculatePerformanceScore(appearances.size()));
        return "players/details";
    }
}
