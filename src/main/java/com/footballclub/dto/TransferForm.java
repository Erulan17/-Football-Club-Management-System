package com.footballclub.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Form/request object for executing a transfer.
 * fromTeamId is what the admin believes the current team is; the service checks it.
 */
public class TransferForm {

    @NotNull(message = "Choose a player")
    private Long playerId;

    private Long fromTeamId;

    @NotNull(message = "Choose the destination team")
    private Long toTeamId;

    @NotNull(message = "Transfer fee is required")
    @PositiveOrZero(message = "Transfer fee cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Fee: at most 2 decimals")
    private BigDecimal fee;

    @PastOrPresent(message = "Transfer date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate transferDate;

    @Size(max = 255, message = "Notes must be at most 255 characters")
    private String notes;

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public Long getFromTeamId() {
        return fromTeamId;
    }

    public void setFromTeamId(Long fromTeamId) {
        this.fromTeamId = fromTeamId;
    }

    public Long getToTeamId() {
        return toTeamId;
    }

    public void setToTeamId(Long toTeamId) {
        this.toTeamId = toTeamId;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(LocalDate transferDate) {
        this.transferDate = transferDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
