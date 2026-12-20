package com.footballclub.repository;

import com.footballclub.entity.Match;
import com.footballclub.entity.MatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByStatusInOrderByMatchDateAsc(Collection<MatchStatus> statuses);

    List<Match> findByStatusOrderByMatchDateDesc(MatchStatus status);

    Page<Match> findByStatus(MatchStatus status, Pageable pageable);

    long countByStatus(MatchStatus status);

    @Query("SELECT COUNT(m) FROM Match m WHERE m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId")
    long countByTeam(@Param("teamId") Long teamId);

    long countByStadiumId(Long stadiumId);

    @Query("""
            SELECT m FROM Match m
            WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId)
            ORDER BY m.matchDate DESC
            """)
    List<Match> findByTeam(@Param("teamId") Long teamId);
}
