package com.footballclub.service;

import com.footballclub.dto.TransferForm;
import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.Team;
import com.footballclub.entity.Transfer;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.exception.InvalidTransferException;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.TeamRepository;
import com.footballclub.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Transfer business logic (migrated from the console project's TransferService).
 *
 * <p>A transfer changes four things: the buyer's budget, the seller's budget, the
 * player's team and the transfer history. They must succeed or fail TOGETHER, so the
 * method is {@code @Transactional}: if any step throws, the database is rolled back
 * and nothing is half-done.</p>
 */
@Service
@Transactional(readOnly = true)
public class TransferService {

    private final TransferRepository transferRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    public TransferService(TransferRepository transferRepository, PlayerRepository playerRepository,
                           TeamRepository teamRepository) {
        this.transferRepository = transferRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }

    public List<Transfer> findAll() {
        return transferRepository.findAllByOrderByTransferDateDescIdDesc();
    }

    public List<Transfer> findRecent() {
        return transferRepository.findTop5ByOrderByTransferDateDescIdDesc();
    }

    public List<Transfer> findByPlayer(Long playerId) {
        return transferRepository.findByPlayerIdOrderByTransferDateDesc(playerId);
    }

    public Transfer findById(Long id) {
        return transferRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Transfer", id));
    }

    @Transactional
    public Transfer executeTransfer(TransferForm form) {
        FootballPlayer player = playerRepository.findById(form.getPlayerId())
                .orElseThrow(() -> new EntityNotFoundException("Player", form.getPlayerId()));
        Team buyer = teamRepository.findById(form.getToTeamId())
                .orElseThrow(() -> new EntityNotFoundException("Team", form.getToTeamId()));
        Team seller = player.getTeam(); // null = free agent
        BigDecimal fee = form.getFee();

        // 1. The "current team" chosen in the form must really be the player's team.
        if (form.getFromTeamId() != null && (seller == null || !Objects.equals(seller.getId(), form.getFromTeamId()))) {
            throw new InvalidTransferException(player.getFullName() + " does not play for the selected current team"
                    + (seller != null ? " (he plays for " + seller.getName() + ")" : " (he is a free agent)"));
        }
        // 2. A player cannot be transferred to the club he already plays for.
        if (buyer.equals(seller)) {
            throw new InvalidTransferException(player.getFullName() + " already plays for " + buyer.getName());
        }
        // 3. His shirt number must be free at the new club.
        if (buyer.hasJerseyNumber(player.getJerseyNumber(), player.getId())) {
            throw new InvalidTransferException("Jersey number " + player.getJerseyNumber() + " is already taken at "
                    + buyer.getName() + ". Change the player's number first.");
        }
        // 4. The buyer must be able to pay (throws InsufficientBudgetException otherwise).
        buyer.spend(fee);
        if (seller != null) {
            seller.earn(fee);
        }
        // 5. Move the player and write the history row.
        buyer.addPlayer(player);
        LocalDate date = form.getTransferDate() != null ? form.getTransferDate() : LocalDate.now();
        return transferRepository.save(new Transfer(player, seller, buyer, fee, date, form.getNotes()));
    }
}
