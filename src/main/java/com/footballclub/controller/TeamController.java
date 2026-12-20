package com.footballclub.controller;

import com.footballclub.entity.Team;
import com.footballclub.service.MatchService;
import com.footballclub.service.StatisticsService;
import com.footballclub.service.TeamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Public team pages. */
@Controller
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;
    private final MatchService matchService;
    private final StatisticsService statisticsService;

    public TeamController(TeamService teamService, MatchService matchService, StatisticsService statisticsService) {
        this.teamService = teamService;
        this.matchService = matchService;
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("teams", teamService.search(q));
        model.addAttribute("standings", statisticsService.getStandings());
        model.addAttribute("q", q);
        return "teams/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Team team = teamService.findById(id);
        model.addAttribute("team", team);
        model.addAttribute("matches", matchService.findByTeam(id));
        return "teams/details";
    }
}
