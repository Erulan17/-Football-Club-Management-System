package com.footballclub.mapper;

import com.footballclub.dto.TransferResponse;
import com.footballclub.entity.Transfer;

public final class TransferMapper {

    private TransferMapper() {
    }

    public static TransferResponse toResponse(Transfer t) {
        return new TransferResponse(t.getId(), t.getPlayer().getId(), t.getPlayer().getFullName(),
                t.getFromTeam() != null ? t.getFromTeam().getName() : "Free agent",
                t.getToTeam().getName(), t.getFee(), t.getTransferDate(), t.getNotes());
    }
}
