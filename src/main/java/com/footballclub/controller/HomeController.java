package com.footballclub.controller;

import com.footballclub.service.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Customer home page and the admin login page. */
@Controller
public class HomeController {

    private final TeamService teamService;
    private final PlayerService playerService;
    private final MatchService matchService;
    private final StatisticsService statisticsService;

    public HomeController(TeamService teamService, PlayerService playerService, MatchService matchService,
                          StatisticsService statisticsService) {
        this.teamService = teamService;
        this.playerService = playerService;
        this.matchService = matchService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", statisticsService.getDashboardStats());
        model.addAttribute("teams", teamService.findAll());
        model.addAttribute("featuredPlayers", playerService.findFeatured());
        model.addAttribute("upcomingMatches", matchService.findUpcoming(4));
        model.addAttribute("recentResults", matchService.findCompleted().stream().limit(4).toList());
        model.addAttribute("standings", statisticsService.getStandings());
        model.addAttribute("topScorers", statisticsService.getTopScorers(5));
        return "index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/admin";
        }
        return "login";
    }
}
