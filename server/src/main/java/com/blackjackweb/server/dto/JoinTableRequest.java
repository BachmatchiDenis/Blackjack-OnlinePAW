package com.blackjackweb.server.dto;

import jakarta.validation.constraints.NotNull;

public record JoinTableRequest(@NotNull Long tableId, @NotNull Long userId) {
}
