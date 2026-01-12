package com.blackjackweb.server.controller;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.domain.GameTable;
import com.blackjackweb.server.domain.PlayerSeat;
import com.blackjackweb.server.dto.CreateTableRequest;
import com.blackjackweb.server.dto.JoinTableRequest;
import com.blackjackweb.server.dto.LeaveTableRequest;
import com.blackjackweb.server.dto.LobbyTableView;
import com.blackjackweb.server.repository.AppUserRepository;
import com.blackjackweb.server.service.GameService;
import com.blackjackweb.server.service.LobbyService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {
    private final LobbyService lobbyService;
    private final AppUserRepository userRepository;
    private final GameService gameService;

    public LobbyController(LobbyService lobbyService, AppUserRepository userRepository, GameService gameService) {
        this.lobbyService = lobbyService;
        this.userRepository = userRepository;
        this.gameService = gameService;
    }

    @GetMapping
    public ResponseEntity<List<LobbyTableView>> listTables() {
        return ResponseEntity.ok(lobbyService.listTables());
    }

    @PostMapping
    public ResponseEntity<GameTable> createTable(@Validated @RequestBody CreateTableRequest request) {
        return ResponseEntity.ok(lobbyService.createTable(request));
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinTable(@Validated @RequestBody JoinTableRequest request) {
        AppUser user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        PlayerSeat seat = lobbyService.joinTable(request, user);
        return ResponseEntity.ok(gameService.hydrateState(seat.getTable(), user));
    }

    @PostMapping("/leave")
    public ResponseEntity<Void> leaveTable(@Validated @RequestBody LeaveTableRequest request) {
        AppUser user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        lobbyService.leaveTable(request.tableId(), user);
        gameService.removePlayer(request.tableId(), user.getId());
        return ResponseEntity.ok().build();
    }
}
