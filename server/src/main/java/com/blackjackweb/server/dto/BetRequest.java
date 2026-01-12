package com.blackjackweb.server.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BetRequest(@NotNull Long tableId, @NotNull Long userId, @Min(1) int amount) {
}
