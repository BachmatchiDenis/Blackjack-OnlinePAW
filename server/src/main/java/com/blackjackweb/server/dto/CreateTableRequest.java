package com.blackjackweb.server.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateTableRequest(
        @NotBlank String name,
        @Min(2) @Max(7) int maxPlayers
) {
}
