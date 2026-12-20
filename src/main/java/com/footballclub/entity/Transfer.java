package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One completed transfer - a row of the transfer history.
 * fromTeam is null when a free agent signs for a club.
 * The object is immutable after creation: history must not be rewritten.
 */
@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private FootballPlayer player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_team_id")
    private Team fromTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_team_id", nullable = false)
    private Team toTeam;

    /** Transfer fee in millions of euros. */
    @Column(name = "fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal fee;

    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Column(name = "notes", length = 255)
    private String notes;

    protected Transfer() {
    }

    public Transfer(FootballPlayer player, Team fromTeam, Team toTeam, BigDecimal fee,
                    LocalDate transferDate, String notes) {
        if (player == null || toTeam == null) {
            throw new BusinessValidationException("Player and destination team are required");
        }
        if (fee == null || fee.signum() < 0) {
            throw new BusinessValidationException("Transfer fee cannot be negative");
        }
        this.player = player;
        this.fromTeam = fromTeam;
        this.toTeam = toTeam;
        this.fee = fee;
        this.transferDate = transferDate != null ? transferDate : LocalDate.now();
        this.notes = (notes == null || notes.isBlank()) ? null : notes.trim();
    }

    public boolean isFreeTransfer() {
        return fee.signum() == 0;
    }

    public Long getId() {
        return id;
    }

    public FootballPlayer getPlayer() {
        return player;
    }

    public Team getFromTeam() {
        return fromTeam;
    }

    public Team getToTeam() {
        return toTeam;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transfer other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Transfer.class.hashCode();
    }

    @Override
    public String toString() {
        return "Transfer{id=" + id + ", fee=" + fee + " M EUR, date=" + transferDate + "}";
    }
}
