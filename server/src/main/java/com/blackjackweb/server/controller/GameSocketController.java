package com.blackjackweb.server.controller;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.dto.BetRequest;
import com.blackjackweb.server.dto.GameSnapshot;
import com.blackjackweb.server.dto.PlayerActionRequest;
import com.blackjackweb.server.repository.AppUserRepository;
import com.blackjackweb.server.service.GameService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

@Controller
public class GameSocketController {
    private final GameService gameService;
    private final AppUserRepository userRepository;

    public GameSocketController(GameService gameService, AppUserRepository userRepository) {
        this.gameService = gameService;
        this.userRepository = userRepository;
    }

    @MessageMapping("/table.bet")
    @SendToUser("/queue/ack")
    public GameSnapshot placeBet(@Payload BetRequest request) {
        AppUser user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return gameService.placeBet(request, user);
    }

    @MessageMapping("/table.action")
    @SendToUser("/queue/ack")
    public GameSnapshot handleAction(@Payload PlayerActionRequest request) {
        AppUser user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return gameService.handleAction(request, user);
    }
}
