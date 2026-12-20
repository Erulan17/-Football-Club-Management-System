package com.footballclub.controller.api;

import com.footballclub.dto.PlayerResponse;
import com.footballclub.dto.TeamForm;
import com.footballclub.dto.TeamResponse;
import com.footballclub.entity.Team;
import com.footballclub.mapper.PlayerMapper;
import com.footballclub.mapper.TeamMapper;
import com.footballclub.service.PlayerService;
import com.footballclub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamApiController {

    private final TeamService teamService;
    private final PlayerService playerService;

    public TeamApiController(TeamService teamService, PlayerService playerService) {
        this.teamService = teamService;
        this.playerService = playerService;
    }

    @GetMapping
    public List<TeamResponse> list(@RequestParam(required = false) String q) {
        return teamService.search(q).stream().map(TeamMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TeamResponse get(@PathVariable Long id) {
        return TeamMapper.toResponse(teamService.findById(id));
    }

    @GetMapping("/{id}/players")
    public List<PlayerResponse> squad(@PathVariable Long id) {
        teamService.findById(id); // 404 if the team does not exist
        return playerService.findByTeam(id).stream().map(PlayerMapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamForm form) {
        Team team = teamService.create(form);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(team.getId()).toUri()).body(TeamMapper.toResponse(team));
    }

    @PutMapping("/{id}")
    public TeamResponse update(@PathVariable Long id, @Valid @RequestBody TeamForm form) {
        return TeamMapper.toResponse(teamService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teamService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
