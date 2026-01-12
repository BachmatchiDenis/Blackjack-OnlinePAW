package com.blackjackweb.server.service;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.domain.GameTable;
import com.blackjackweb.server.dto.BetRequest;
import com.blackjackweb.server.dto.GameSnapshot;
import com.blackjackweb.server.dto.PlayerActionRequest;
import com.blackjackweb.server.game.GameState;
import com.blackjackweb.server.game.PlayerState;
import com.blackjackweb.server.repository.AppUserRepository;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {
    private static final long NEXT_ROUND_DELAY_MS = 10_000L;
    private final Map<Long, GameState> states = new ConcurrentHashMap<>();
    private final Map<Long, ScheduledFuture<?>> roundTimers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final SimpMessagingTemplate messagingTemplate;
    private final AppUserRepository userRepository;

    public GameService(SimpMessagingTemplate messagingTemplate, AppUserRepository userRepository) {
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
    }

    public GameSnapshot hydrateState(GameTable table, AppUser user) {
        GameState state = states.computeIfAbsent(table.getId(), id -> new GameState(table.getId(), table.getName()));
        if (user.getChips() <= 0) {
            throw new IllegalStateException("Player is out of chips");
        }
        boolean exists = state.players().stream().anyMatch(p -> Objects.equals(p.getUserId(), user.getId()));
        if (!exists) {
            state.addPlayer(new PlayerState(user.getId(), user.getUsername(), user.getChips(), user.getColor()));
        } else {
            PlayerState player = findPlayer(state, user.getId());
            player.setChips(user.getChips());
            player.setColor(user.getColor());
        }
        return toSnapshot(state);
    }

    @Transactional
    public GameSnapshot placeBet(BetRequest request, AppUser user) {
        GameState state = getState(request.tableId());
        if (user.getChips() <= 0) {
            throw new IllegalStateException("Player is out of chips");
        }
        PlayerState player = findPlayer(state, user.getId());
        if (request.amount() > user.getChips()) {
            throw new IllegalArgumentException("Fonduri insuficiente");
        }
        user.setChips(user.getChips() - request.amount());
        userRepository.save(user);
        player.placeBet(request.amount());
        if (!state.isRoundActive()) {
            Long nextRoundStart = state.getNextRoundStart();
            if (nextRoundStart == null) {
                beginRound(state);
            } else if (System.currentTimeMillis() >= nextRoundStart) {
                beginRound(state);
            }
        }
        GameSnapshot snapshot = toSnapshot(state);
        broadcast(state, snapshot);
        return snapshot;
    }

    public GameSnapshot handleAction(PlayerActionRequest request, AppUser user) {
        GameState state = getState(request.tableId());
        PlayerState player = findPlayer(state, user.getId());
        switch (request.action().toUpperCase()) {
            case "HIT" -> player.getHand().add(state.deck().draw());
            case "STAND" -> player.getHand().stand();
            case "DOUBLE" -> {
                player.placeBet(player.getBet() * 2);
                player.getHand().add(state.deck().draw());
                player.getHand().stand();
            }
            case "SPLIT" -> {
                // Splitting is represented as a no-op placeholder until extended hands are supported.
            }
            default -> throw new IllegalArgumentException("Unsupported action: " + request.action());
        }
        advanceTurnIfNeeded(state);
        if (allPlayersDone(state)) {
            playDealer(state);
            String roundSummary = settleRound(state);
            state.setLastResultMessage(roundSummary);
            state.setRoundActive(false);
            boolean hasActivePlayers = removeBrokePlayers(state);
            if (hasActivePlayers) {
                scheduleNextRound(state);
            } else {
                state.setNextRoundStart(null);
            }
        }
        GameSnapshot snapshot = toSnapshot(state);
        broadcast(state, snapshot);
        return snapshot;
    }

    private void advanceTurnIfNeeded(GameState state) {
        if (!state.currentPlayer().getHand().isStanding() && !state.currentPlayer().getHand().isBusted()) {
            return;
        }
        state.advanceTurn();
    }

    private boolean allPlayersDone(GameState state) {
        return state.players().stream().allMatch(p -> p.getHand().isStanding() || p.getHand().isBusted());
    }

    private void playDealer(GameState state) {
        while (state.dealerHand().bestValue() < 17) {
            state.dealerHand().add(state.deck().draw());
        }
        state.dealerHand().stand();
    }

    private String settleRound(GameState state) {
        final int dealerValue = state.dealerHand().bestValue();
        final boolean dealerBust = dealerValue > 21;
        List<String> winners = new ArrayList<>();
        List<String> pushes = new ArrayList<>();
        state.players().forEach(player -> {
            if (player.getBet() == 0) {
                return;
            }
            int payout = 0;
            int playerValue = player.getHand().bestValue();
            if (player.getHand().isBusted()) {
                payout = 0;
            } else if (dealerBust || playerValue > dealerValue) {
                payout = player.getBet() * 2;
                winners.add(player.getUsername());
            } else if (playerValue == dealerValue) {
                payout = player.getBet();
                pushes.add(player.getUsername());
            }
            if (payout > 0) {
                final int winnings = payout;
                player.credit(winnings);
                userRepository.findById(player.getUserId()).ifPresent(dbUser -> {
                    dbUser.setChips(dbUser.getChips() + winnings);
                    userRepository.save(dbUser);
                });
            }
            player.clearBet();
        });
        if (!winners.isEmpty()) {
            return winners.size() == 1
                    ? winners.get(0) + " a câștigat runda"
                    : "Câștigători: " + String.join(", ", winners);
        }
        if (!pushes.isEmpty()) {
            return "Push pentru " + String.join(", ", pushes);
        }
        return "Dealerul câștigă runda";
    }

    private PlayerState findPlayer(GameState state, Long userId) {
        return state.players().stream()
                .filter(p -> Objects.equals(p.getUserId(), userId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Player not at table"));
    }

    public void removePlayer(Long tableId, Long userId) {
        GameState state = states.get(tableId);
        if (state == null) {
            return;
        }
        boolean removed = state.removePlayer(userId);
        if (!removed) {
            return;
        }
        if (state.players().isEmpty()) {
            ScheduledFuture<?> future = roundTimers.remove(tableId);
            if (future != null) {
                future.cancel(false);
            }
            states.remove(tableId);
        } else {
            GameSnapshot snapshot = toSnapshot(state);
            broadcast(state, snapshot);
        }
    }

    private GameState getState(Long tableId) {
        GameState state = states.get(tableId);
        if (state == null) {
            throw new IllegalArgumentException("State not initialized");
        }
        return state;
    }

    private GameSnapshot toSnapshot(GameState state) {
        var players = state.players().stream()
            .map(player -> new GameSnapshot.PlayerView(
                player.getUserId(),
                player.getUsername(),
                player.getColor(),
                player.getChips(),
                player.getBet(),
                player.getHand().bestValue(),
                player.getHand().cards().stream().map(Object::toString).toList(),
                player.getHand().isStanding(),
                player.getHand().isBusted(),
                player.getHand().canSplit(),
                player.getHand().canDoubleDown()
            ))
            .toList();
        return new GameSnapshot(
                state.getTableId(),
                state.getTableName(),
                state.isRoundActive() ? "IN_PLAY" : "WAITING",
                players,
                state.dealerHand().cards().stream().map(Object::toString).toList(),
                state.dealerHand().bestValue(),
                state.players().isEmpty() ? null : state.currentPlayer().getUsername(),
                state.deck().remaining(),
                state.getNextRoundStart(),
                state.getLastResultMessage()
        );
    }

    private void broadcast(GameState state, GameSnapshot snapshot) {
        messagingTemplate.convertAndSend("/topic/table." + state.getTableId(), snapshot);
    }

    private void scheduleNextRound(GameState state) {
        if (state.players().isEmpty()) {
            state.setNextRoundStart(null);
            return;
        }
        long startAt = System.currentTimeMillis() + NEXT_ROUND_DELAY_MS;
        state.setNextRoundStart(startAt);
        ScheduledFuture<?> existing = roundTimers.remove(state.getTableId());
        if (existing != null) {
            existing.cancel(false);
        }
        ScheduledFuture<?> future = scheduler.schedule(
                () -> autoStartRound(state.getTableId()),
                NEXT_ROUND_DELAY_MS,
                TimeUnit.MILLISECONDS
        );
        roundTimers.put(state.getTableId(), future);
    }

    private void autoStartRound(Long tableId) {
        GameState state = getState(tableId);
        synchronized (state) {
            roundTimers.remove(tableId);
            if (state.isRoundActive()) {
                state.setNextRoundStart(null);
                return;
            }
            boolean hasBet = state.players().stream().anyMatch(p -> p.getBet() > 0);
            if (!hasBet) {
                state.setNextRoundStart(null);
                GameSnapshot snapshot = toSnapshot(state);
                broadcast(state, snapshot);
                return;
            }
            beginRound(state);
            GameSnapshot snapshot = toSnapshot(state);
            broadcast(state, snapshot);
        }
    }

    private void beginRound(GameState state) {
        state.startRound();
        state.dealOpeningCards();
        state.setCurrentPlayerIndex(0);
        state.setNextRoundStart(null);
        ScheduledFuture<?> existing = roundTimers.remove(state.getTableId());
        if (existing != null) {
            existing.cancel(false);
        }
    }

    private boolean removeBrokePlayers(GameState state) {
        state.removePlayersWithoutChips();
        if (state.players().isEmpty()) {
            ScheduledFuture<?> future = roundTimers.remove(state.getTableId());
            if (future != null) {
                future.cancel(false);
            }
            states.remove(state.getTableId());
            return false;
        }
        return true;
    }

    @PreDestroy
    public void shutdownScheduler() {
        scheduler.shutdownNow();
    }
}
