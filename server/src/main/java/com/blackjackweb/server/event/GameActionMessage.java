package com.blackjackweb.server.event;

public record GameActionMessage(Long tableId, Long userId, String type, int amount, String action) {
}
