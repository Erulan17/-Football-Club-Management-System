package com.footballclub.controller;

import com.footballclub.entity.Match;
import com.footballclub.service.MatchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/** Public match pages: upcoming fixtures and results. */
@Controller
@RequestMapping("/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("upcoming", matchService.findUpcoming());
        model.addAttribute("completed", matchService.findCompleted());
        return "matches/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Match match = matchService.findById(id);
        model.addAttribute("match", match);
        model.addAttribute("homeLineup", match.getLineupOf(match.getHomeTeam()));
        model.addAttribute("awayLineup", match.getLineupOf(match.getAwayTeam()));
        return "matches/details";
    }
}
