package com.footballclub.controller.api;

import com.footballclub.dto.PlayerForm;
import com.footballclub.dto.PlayerResponse;
import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.PlayerPosition;
import com.footballclub.mapper.PlayerMapper;
import com.footballclub.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** REST API for players. GET is public; POST/PUT/DELETE need an ADMIN (HTTP Basic). */
@RestController
@RequestMapping("/api/players")
public class PlayerApiController {

    private final PlayerService playerService;

    public PlayerApiController(PlayerService playerService) {
        this.playerService = playerService;
    }

    /** GET /api/players?q=messi&position=FORWARD&teamId=1&sort=valueDesc&page=0&size=20 */
    @GetMapping
    public List<PlayerResponse> list(@RequestParam(required = false) String q,
                                     @RequestParam(required = false) PlayerPosition position,
                                     @RequestParam(required = false) Long teamId,
                                     @RequestParam(defaultValue = "name") String sort,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "100") int size) {
        return playerService.search(q, position, teamId, sort, page, Math.min(Math.max(size, 1), 200))
                .map(PlayerMapper::toResponse)
                .getContent();
    }

    @GetMapping("/{id}")
    public PlayerResponse get(@PathVariable Long id) {
        return PlayerMapper.toResponse(playerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PlayerResponse> create(@Valid @RequestBody PlayerForm form) {
        FootballPlayer player = playerService.create(form);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(player.getId()).toUri();
        return ResponseEntity.created(location).body(PlayerMapper.toResponse(player)); // 201 Created
    }

    @PutMapping("/{id}")
    public PlayerResponse update(@PathVariable Long id, @Valid @RequestBody PlayerForm form) {
        return PlayerMapper.toResponse(playerService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        playerService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
