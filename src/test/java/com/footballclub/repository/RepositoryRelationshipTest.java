package com.footballclub.repository;

import com.footballclub.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Repository tests against a real (in-memory) H2 database created from schema.sql.
 * They prove that the JPA mappings, the relationships and the custom queries work.
 */
@DataJpaTest
class RepositoryRelationshipTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private MatchRepository matchRepository;
    @Autowired
    private TransferRepository transferRepository;
    @Autowired
    private CoachRepository coachRepository;

    private Team alpha;
    private Team beta;

    @BeforeEach
    void setUp() {
        Coach coach = em.persist(new Coach("Coach One", "Spain", 10, "4-3-3"));
        em.persist(new Coach("Coach Free", "Italy", 3, null));
        Stadium stadium = em.persist(new Stadium("Alpha Arena", "Alpha City", 40000, 2000));
        alpha = new Team("Alpha FC", "ALP", "Spain", 1900, new BigDecimal("100"), "#111111");
        alpha.setCoach(coach);
        alpha.setStadium(stadium);
        alpha = em.persist(alpha);
        beta = em.persist(new Team("Beta FC", "BET", "England", 1901, new BigDecimal("50"), "#222222"));

        Forward striker = new Forward("Zed Striker", 24, "Norway", 9, new BigDecimal("90"), 20, 4);
        Defender back = new Defender("Adam Back", 28, "France", 4, new BigDecimal("30"), 50, 30);
        Goalkeeper keeper = new Goalkeeper("Bob Keeper", 31, "Brazil", 1, new BigDecimal("10"), 70, 12);
        alpha.addPlayer(striker);
        alpha.addPlayer(back);
        beta.addPlayer(keeper);
        em.persist(striker);
        em.persist(back);
        em.persist(keeper);
        em.flush();
        em.clear(); // force the next reads to come from the database
    }

    @Test
    void joinedInheritanceLoadsTheCorrectSubclasses() {
        assertThat(playerRepository.findAllByOrderByFullNameAsc())
                .extracting(p -> p.getClass().getSimpleName())
                .containsExactly("Defender", "Goalkeeper", "Forward");
    }

    @Test
    void teamOneToManyPlayersAndOneToOneCoachAndStadium() {
        Team team = teamRepository.findByNameIgnoreCase("alpha fc").orElseThrow();
        assertThat(team.getPlayers()).extracting(FootballPlayer::getJerseyNumber).containsExactly(4, 9); // @OrderBy
        assertThat(team.getCoach().getFullName()).isEqualTo("Coach One");
        assertThat(team.getStadium().getName()).isEqualTo("Alpha Arena");
        assertThat(team.getSquadValue()).isEqualByComparingTo("120");
        assertThat(coachRepository.findUnassigned()).extracting(Coach::getFullName).containsExactly("Coach Free");
    }

    @Test
    void searchFiltersByNamePositionAndTeamWithSorting() {
        PageRequest byValue = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "marketValue"));

        Page<FootballPlayer> all = playerRepository.search("", null, null, byValue);
        assertThat(all.getContent()).extracting(FootballPlayer::getFullName)
                .containsExactly("Zed Striker", "Adam Back", "Bob Keeper");

        assertThat(playerRepository.search("STRIK", null, null, byValue).getContent())
                .extracting(FootballPlayer::getFullName).containsExactly("Zed Striker");
        assertThat(playerRepository.search("", "DEFENDER", null, byValue).getContent())
                .extracting(FootballPlayer::getFullName).containsExactly("Adam Back");
        assertThat(playerRepository.search("", null, beta.getId(), byValue).getContent())
                .extracting(FootballPlayer::getFullName).containsExactly("Bob Keeper");
        assertThat(playerRepository.search("", null, null, PageRequest.of(0, 2)).getTotalPages()).isEqualTo(2);
    }

    @Test
    void jerseyNumberIsUniqueInsideATeam() {
        Team team = teamRepository.findById(alpha.getId()).orElseThrow();
        Forward duplicate = new Forward("Copy Nine", 20, "Spain", 9, BigDecimal.ONE, 0, 0);
        team.addPlayer(duplicate);
        assertThatThrownBy(() -> playerRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void matchWithLineupIsTheManyToManyRelationship() {
        Team a = teamRepository.findById(alpha.getId()).orElseThrow();
        Team b = teamRepository.findById(beta.getId()).orElseThrow();
        Match match = new Match(a, b, null, LocalDateTime.now().minusDays(1), "Cup");
        match.recordResult(1, 0);
        for (FootballPlayer p : playerRepository.findAll()) {
            match.addToLineup(p, true, 90);
        }
        Long id = matchRepository.saveAndFlush(match).getId(); // lineup saved by cascade
        em.clear();

        Match loaded = matchRepository.findById(id).orElseThrow();
        assertThat(loaded.getLineup()).hasSize(3);
        assertThat(loaded.getLineupOf(loaded.getHomeTeam())).hasSize(2);
        assertThat(loaded.getVenue().getName()).isEqualTo("Alpha Arena"); // home stadium by default
        assertThat(matchRepository.countByTeam(beta.getId())).isEqualTo(1);
        assertThat(matchRepository.findByStatusOrderByMatchDateDesc(MatchStatus.FINISHED)).hasSize(1);
    }

    @Test
    void deletingAPlayerCascadesToHisTransfers() {
        FootballPlayer keeper = playerRepository.search("Keeper", null, null, PageRequest.of(0, 1)).getContent().get(0);
        Team a = teamRepository.findById(alpha.getId()).orElseThrow();
        transferRepository.saveAndFlush(new Transfer(keeper, a, keeper.getTeam(), BigDecimal.TEN, LocalDate.now(), null));
        assertThat(transferRepository.count()).isEqualTo(1);
        em.clear();

        FootballPlayer reloaded = playerRepository.findById(keeper.getId()).orElseThrow();
        reloaded.getTeam().removePlayer(reloaded);
        playerRepository.delete(reloaded);
        playerRepository.flush();

        assertThat(transferRepository.count()).isZero();
        assertThat(playerRepository.count()).isEqualTo(2);
    }
}
