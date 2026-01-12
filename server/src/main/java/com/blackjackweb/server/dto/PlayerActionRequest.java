package com.blackjackweb.server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlayerActionRequest(
        @NotNull Long tableId,
        @NotNull Long userId,
        @NotBlank String action
) {
}
