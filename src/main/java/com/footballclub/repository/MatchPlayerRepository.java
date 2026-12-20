package com.footballclub.repository;

import com.footballclub.entity.MatchPlayer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchPlayerRepository extends JpaRepository<MatchPlayer, Long> {

    List<MatchPlayer> findByPlayerIdOrderByMatchMatchDateDesc(Long playerId);

    long countByPlayerId(Long playerId);

    long countByTeamAtMatchId(Long teamId);
}
