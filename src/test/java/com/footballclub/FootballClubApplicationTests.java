package com.footballclub;

import com.footballclub.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Starts the whole application (schema.sql + Hibernate validation + DemoDataLoader)
 * and checks that the demo data required by the assignment is present.
 */
@SpringBootTest
@ActiveProfiles("test")
class FootballClubApplicationTests {

    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private CoachRepository coachRepository;
    @Autowired
    private StadiumRepository stadiumRepository;
    @Autowired
    private MatchRepository matchRepository;
    @Autowired
    private TransferRepository transferRepository;
    @Autowired
    private RegistrationRepository registrationRepository;

    @Test
    void contextStartsAndDemoDataIsLoaded() {
        assertThat(teamRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(playerRepository.count()).isGreaterThanOrEqualTo(20);
        assertThat(coachRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(stadiumRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(matchRepository.count()).isGreaterThanOrEqualTo(10);
        assertThat(transferRepository.count()).isGreaterThanOrEqualTo(3);
        assertThat(registrationRepository.count()).isGreaterThanOrEqualTo(3);
    }
}
