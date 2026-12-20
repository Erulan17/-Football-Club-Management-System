package com.footballclub.controller.api;

import com.footballclub.dto.DashboardStats;
import com.footballclub.dto.StandingRow;
import com.footballclub.dto.TopPlayer;
import com.footballclub.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsApiController {

    private final StatisticsService statisticsService;

    public StatisticsApiController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public DashboardStats summary() {
        return statisticsService.getDashboardStats();
    }

    @GetMapping("/standings")
    public List<StandingRow> standings() {
        return statisticsService.getStandings();
    }

    @GetMapping("/top-scorers")
    public List<TopPlayer> topScorers(@RequestParam(defaultValue = "5") int limit) {
        return statisticsService.getTopScorers(limit);
    }

    @GetMapping("/top-performers")
    public List<TopPlayer> topPerformers(@RequestParam(defaultValue = "5") int limit) {
        return statisticsService.getTopPerformers(limit);
    }
}
