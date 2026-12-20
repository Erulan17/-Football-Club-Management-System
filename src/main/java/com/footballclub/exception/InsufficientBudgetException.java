package com.footballclub.exception;

import java.math.BigDecimal;

/** Thrown when a team cannot pay a transfer fee (HTTP 422). */
public class InsufficientBudgetException extends FootballClubException {

    private final BigDecimal available;
    private final BigDecimal required;

    public InsufficientBudgetException(String teamName, BigDecimal available, BigDecimal required) {
        super(String.format("%s cannot afford this transfer: budget is %s M EUR, fee is %s M EUR",
                teamName, available.toPlainString(), required.toPlainString()));
        this.available = available;
        this.required = required;
    }

    public BigDecimal getAvailable() {
        return available;
    }

    public BigDecimal getRequired() {
        return required;
    }
}
