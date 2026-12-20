package com.footballclub.repository;

import com.footballclub.entity.FootballPlayer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository for the whole player hierarchy. Because it is typed with the abstract
 * FootballPlayer, every query returns real Forward / Defender / Goalkeeper objects.
 * Spring Data generates the implementation of this interface at runtime.
 */
public interface PlayerRepository extends JpaRepository<FootballPlayer, Long> {

    /**
     * Search + filters in one query. Every filter is optional:
     * an empty name matches everyone, a null position or team is ignored.
     */
    @Query("""
            SELECT p FROM FootballPlayer p
            WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :name, '%'))
              AND (:position IS NULL OR p.positionCode = :position)
              AND (:teamId IS NULL OR p.team.id = :teamId)
            """)
    Page<FootballPlayer> search(@Param("name") String name,
                                @Param("position") String position,
                                @Param("teamId") Long teamId,
                                Pageable pageable);

    // Derived query methods: Spring builds the SQL from the method name.
    List<FootballPlayer> findByTeamIdOrderByJerseyNumberAsc(Long teamId);

    List<FootballPlayer> findByTeamIsNullOrderByFullNameAsc();

    List<FootballPlayer> findTop4ByOrderByMarketValueDesc();

    List<FootballPlayer> findAllByOrderByFullNameAsc();

    boolean existsByTeamIdAndJerseyNumber(Long teamId, int jerseyNumber);

    boolean existsByTeamIdAndJerseyNumberAndIdNot(Long teamId, int jerseyNumber, Long id);

    long countByTeamId(Long teamId);

    @Query("SELECT COALESCE(SUM(p.marketValue), 0) FROM FootballPlayer p")
    java.math.BigDecimal sumMarketValue();
}
