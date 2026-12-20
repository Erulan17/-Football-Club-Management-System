package com.footballclub.controller.admin;

import com.footballclub.service.MatchService;
import com.footballclub.service.StatisticsService;
import com.footballclub.service.TransferService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Admin dashboard with totals, rankings and the recent-activity feed. */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final StatisticsService statisticsService;
    private final MatchService matchService;
    private final TransferService transferService;

    public AdminDashboardController(StatisticsService statisticsService, MatchService matchService,
                                    TransferService transferService) {
        this.statisticsService = statisticsService;
        this.matchService = matchService;
        this.transferService = transferService;
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("stats", statisticsService.getDashboardStats());
        model.addAttribute("activities", statisticsService.getRecentActivities(8));
        model.addAttribute("topPerformers", statisticsService.getTopPerformers(5));
        model.addAttribute("topScorers", statisticsService.getTopScorers(5));
        model.addAttribute("bestDefenders", statisticsService.getBestDefenders(5));
        model.addAttribute("averageAge", statisticsService.getAverageAgeByPosition());
        model.addAttribute("countByPosition", statisticsService.getPlayerCountByPosition());
        model.addAttribute("upcomingMatches", matchService.findUpcoming(5));
        model.addAttribute("recentTransfers", transferService.findRecent());
        return "admin/dashboard";
    }
}
