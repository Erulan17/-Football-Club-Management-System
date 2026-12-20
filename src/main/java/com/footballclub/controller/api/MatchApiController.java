package com.footballclub.controller.api;

import com.footballclub.dto.MatchForm;
import com.footballclub.dto.MatchResponse;
import com.footballclub.dto.ScoreForm;
import com.footballclub.entity.Match;
import com.footballclub.mapper.MatchMapper;
import com.footballclub.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchApiController {

    private final MatchService matchService;

    public MatchApiController(MatchService matchService) {
        this.matchService = matchService;
    }

    /** GET /api/matches?scope=upcoming|completed|all */
    @GetMapping
    public List<MatchResponse> list(@RequestParam(defaultValue = "all") String scope) {
        List<Match> matches = switch (scope) {
            case "upcoming" -> matchService.findUpcoming();
            case "completed" -> matchService.findCompleted();
            default -> matchService.findAll();
        };
        return matches.stream().map(MatchMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public MatchResponse get(@PathVariable Long id) {
        return MatchMapper.toResponse(matchService.findById(id));
    }

    @PostMapping
    public ResponseEntity<MatchResponse> create(@Valid @RequestBody MatchForm form) {
        Match match = matchService.create(form);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(match.getId()).toUri()).body(MatchMapper.toResponse(match));
    }

    @PutMapping("/{id}")
    public MatchResponse update(@PathVariable Long id, @Valid @RequestBody MatchForm form) {
        return MatchMapper.toResponse(matchService.update(id, form));
    }

    /** PATCH /api/matches/{id}/result  {"homeGoals":2,"awayGoals":1,"status":"FINISHED"} */
    @PatchMapping("/{id}/result")
    public MatchResponse updateResult(@PathVariable Long id, @Valid @RequestBody ScoreForm form) {
        return MatchMapper.toResponse(matchService.updateResult(id, form.getStatus(), form.getHomeGoals(),
                form.getAwayGoals()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
