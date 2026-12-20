package com.footballclub.service;

import com.footballclub.dto.TransferForm;
import com.footballclub.entity.Forward;
import com.footballclub.entity.Team;
import com.footballclub.entity.Transfer;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.exception.InsufficientBudgetException;
import com.footballclub.exception.InvalidTransferException;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.TeamRepository;
import com.footballclub.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Transfer business logic tested in isolation: the repositories are Mockito mocks. */
@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private TeamRepository teamRepository;

    @InjectMocks
    private TransferService transferService;

    private Team seller;
    private Team buyer;
    private Forward player;

    @BeforeEach
    void setUp() {
        seller = new Team("Seller FC", "SEL", "Spain", 1900, new BigDecimal("50.00"), "#111111");
        buyer = new Team("Buyer FC", "BUY", "England", 1900, new BigDecimal("100.00"), "#222222");
        ReflectionTestUtils.setField(seller, "id", 1L);
        ReflectionTestUtils.setField(buyer, "id", 2L);
        player = new Forward("Test Striker", 25, "France", 9, new BigDecimal("60.00"), 10, 2);
        ReflectionTestUtils.setField(player, "id", 10L);
        seller.addPlayer(player);
    }

    private TransferForm form(Long fromTeamId, Long toTeamId, String fee) {
        TransferForm form = new TransferForm();
        form.setPlayerId(10L);
        form.setFromTeamId(fromTeamId);
        form.setToTeamId(toTeamId);
        form.setFee(new BigDecimal(fee));
        return form;
    }

    private void stubLookups() {
        when(playerRepository.findById(10L)).thenReturn(Optional.of(player));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(buyer));
    }

    @Test
    void successfulTransferMovesMoneyAndPlayerAndSavesHistory() {
        stubLookups();
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        Transfer result = transferService.executeTransfer(form(1L, 2L, "40.00"));

        assertThat(buyer.getBudget()).isEqualByComparingTo("60.00");   // 100 - 40
        assertThat(seller.getBudget()).isEqualByComparingTo("90.00");  // 50 + 40
        assertThat(player.getTeam()).isSameAs(buyer);
        assertThat(buyer.getPlayers()).contains(player);
        assertThat(seller.getPlayers()).doesNotContain(player);

        ArgumentCaptor<Transfer> saved = ArgumentCaptor.forClass(Transfer.class);
        verify(transferRepository).save(saved.capture());
        assertThat(saved.getValue().getFromTeam()).isSameAs(seller);
        assertThat(saved.getValue().getToTeam()).isSameAs(buyer);
        assertThat(saved.getValue().getFee()).isEqualByComparingTo("40.00");
        assertThat(result.getTransferDate()).isNotNull();
    }

    @Test
    void insufficientBudgetIsRejectedAndNothingChanges() {
        stubLookups();

        assertThatThrownBy(() -> transferService.executeTransfer(form(1L, 2L, "150.00")))
                .isInstanceOf(InsufficientBudgetException.class)
                .hasMessageContaining("Buyer FC cannot afford");

        assertThat(buyer.getBudget()).isEqualByComparingTo("100.00");
        assertThat(seller.getBudget()).isEqualByComparingTo("50.00");
        assertThat(player.getTeam()).isSameAs(seller);
        verify(transferRepository, never()).save(any());
    }

    @Test
    void cannotTransferToTheSameTeam() {
        when(playerRepository.findById(10L)).thenReturn(Optional.of(player));
        when(teamRepository.findById(1L)).thenReturn(Optional.of(seller));

        assertThatThrownBy(() -> transferService.executeTransfer(form(1L, 1L, "1.00")))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("already plays for Seller FC");
        verify(transferRepository, never()).save(any());
    }

    @Test
    void selectedCurrentTeamMustMatchTheRealTeam() {
        stubLookups();

        assertThatThrownBy(() -> transferService.executeTransfer(form(2L, 2L, "1.00")))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("does not play for the selected current team");
    }

    @Test
    void jerseyNumberMustBeFreeAtTheNewClub() {
        Forward other = new Forward("Other Nine", 24, "Spain", 9, BigDecimal.ONE, 0, 0);
        ReflectionTestUtils.setField(other, "id", 11L);
        buyer.addPlayer(other);
        stubLookups();

        assertThatThrownBy(() -> transferService.executeTransfer(form(1L, 2L, "10.00")))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("Jersey number 9 is already taken");
        assertThat(buyer.getBudget()).isEqualByComparingTo("100.00");
    }

    @Test
    void freeAgentCanSignWithoutSeller() {
        seller.removePlayer(player);
        stubLookups();
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        Transfer result = transferService.executeTransfer(form(null, 2L, "0"));

        assertThat(result.getFromTeam()).isNull();
        assertThat(result.isFreeTransfer()).isTrue();
        assertThat(player.getTeam()).isSameAs(buyer);
    }

    @Test
    void unknownPlayerGivesNotFound() {
        when(playerRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transferService.executeTransfer(form(1L, 2L, "1.00")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Player with id 10 was not found");
    }
}
