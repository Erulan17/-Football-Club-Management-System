package com.footballclub.service;

import com.footballclub.dto.PlayerForm;
import com.footballclub.entity.*;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.MatchPlayerRepository;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.RegistrationRepository;
import com.footballclub.repository.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private TeamRepository teamRepository;
    @Mock
    private MatchPlayerRepository matchPlayerRepository;
    @Mock
    private RegistrationRepository registrationRepository;

    @InjectMocks
    private PlayerService playerService;

    private Team team;

    @BeforeEach
    void setUp() {
        team = new Team("Test FC", "TFC", "Kyrgyzstan", 2000, new BigDecimal("10"), "#000000");
        ReflectionTestUtils.setField(team, "id", 1L);
    }

    private PlayerForm validForm(PlayerPosition position) {
        PlayerForm form = new PlayerForm();
        form.setFullName("New Player");
        form.setAge(22);
        form.setNationality("Kyrgyzstan");
        form.setPosition(position);
        form.setJerseyNumber(7);
        form.setMarketValue(new BigDecimal("3.50"));
        form.setTeamId(1L);
        form.setSaves(12);
        form.setCleanSheets(3);
        return form;
    }

    @Test
    void createBuildsTheRightSubclassAndAddsItToTheTeam() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        when(playerRepository.existsByTeamIdAndJerseyNumber(1L, 7)).thenReturn(false);
        when(playerRepository.save(any(FootballPlayer.class))).thenAnswer(inv -> inv.getArgument(0));

        FootballPlayer created = playerService.create(validForm(PlayerPosition.GOALKEEPER));

        assertThat(created).isInstanceOf(Goalkeeper.class);
        assertThat(((Goalkeeper) created).getSaves()).isEqualTo(12);
        assertThat(created.getTeam()).isSameAs(team);
        assertThat(team.getPlayers()).containsExactly(created);
        verify(playerRepository).save(created);
    }

    @Test
    void createRejectsATakenJerseyNumber() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        when(playerRepository.existsByTeamIdAndJerseyNumber(1L, 7)).thenReturn(true);

        assertThatThrownBy(() -> playerService.create(validForm(PlayerPosition.FORWARD)))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("Jersey number 7 is already taken at Test FC");
        verify(playerRepository, never()).save(any());
    }

    @Test
    void createWithUnknownTeamFails() {
        when(teamRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.create(validForm(PlayerPosition.FORWARD)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateChangesFieldsAndStatistics() {
        Forward existing = new Forward("Old Name", 30, "Spain", 7, BigDecimal.TEN, 1, 1);
        ReflectionTestUtils.setField(existing, "id", 5L);
        when(playerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        PlayerForm form = validForm(PlayerPosition.FORWARD);
        form.setGoals(20);

        playerService.update(5L, form);

        assertThat(existing.getFullName()).isEqualTo("New Player");
        assertThat(existing.getGoals()).isEqualTo(20);
        assertThat(existing.getTeam()).isSameAs(team);
    }

    @Test
    void positionOfAnExistingPlayerCannotChange() {
        Forward existing = new Forward("Old Name", 30, "Spain", 7, BigDecimal.TEN, 1, 1);
        when(playerRepository.findById(5L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> playerService.update(5L, validForm(PlayerPosition.DEFENDER)))
                .isInstanceOf(BusinessValidationException.class);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(playerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.findById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Player with id 99 was not found");
    }

    @Test
    void searchPassesFiltersToTheRepository() {
        Page<FootballPlayer> page = new PageImpl<>(List.of());
        when(playerRepository.search(eq("haa"), eq("FORWARD"), eq(3L), any(Pageable.class))).thenReturn(page);

        Page<FootballPlayer> result = playerService.search(" haa ", PlayerPosition.FORWARD, 3L, "valueDesc", 0, 10);

        assertThat(result).isSameAs(page);
        verify(playerRepository).search(eq("haa"), eq("FORWARD"), eq(3L),
                argThat(p -> p.getSort().getOrderFor("marketValue") != null
                        && p.getSort().getOrderFor("marketValue").isDescending()));
    }

    @Test
    void deleteRemovesPlayerFromTeam() {
        Forward existing = new Forward("Gone Soon", 30, "Spain", 7, BigDecimal.TEN, 1, 1);
        ReflectionTestUtils.setField(existing, "id", 5L);
        team.addPlayer(existing);
        when(playerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(registrationRepository.findByCreatedPlayerId(5L)).thenReturn(List.of());

        playerService.delete(5L);

        assertThat(team.getPlayers()).isEmpty();
        verify(playerRepository).delete(existing);
    }
}
