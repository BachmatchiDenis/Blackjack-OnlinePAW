package com.blackjackweb.server.dto;

public record LobbyTableView(Long id, String name, int maxPlayers, String status, int playerCount) {
}
