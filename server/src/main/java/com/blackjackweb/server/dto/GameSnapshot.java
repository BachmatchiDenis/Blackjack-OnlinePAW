package com.blackjackweb.server.dto;

import java.util.List;

public record GameSnapshot(
    Long tableId,
    String tableName,
    String status,
    List<PlayerView> players,
    List<String> dealerHand,
    int dealerValue,
    String currentTurn,
    int deckCount,
    Long nextRoundStart,
    String lastResult
) {
    public record PlayerView(
        Long userId,
        String username,
        String color,
        int chips,
        int bet,
        int total,
        List<String> cards,
        boolean standing,
        boolean busted,
        boolean canSplit,
        boolean canDoubleDown
    ) {
    }
}
