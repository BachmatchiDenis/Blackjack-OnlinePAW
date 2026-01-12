package com.blackjackweb.server.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class GameState {
    private final Long tableId;
    private final String tableName;
    private final List<PlayerState> players = new ArrayList<>();
    private final Hand dealerHand = new Hand();
    private Deck deck = new Deck(4);
    private int currentPlayerIndex;
    private boolean roundActive;
    private Long nextRoundStart;
    private String lastResultMessage;

    public GameState(Long tableId, String tableName) {
        this.tableId = tableId;
        this.tableName = tableName;
    }

    public void addPlayer(PlayerState player) {
        players.add(player);
    }

    public void startRound() {
        roundActive = true;
        deck = new Deck(4);
        dealerHand.reset();
        players.forEach(player -> player.getHand().reset());
        currentPlayerIndex = 0;
        nextRoundStart = null;
        lastResultMessage = null;
    }

    public void dealOpeningCards() {
        for (PlayerState state : players) {
            state.getHand().add(deck.draw());
            state.getHand().add(deck.draw());
        }
        dealerHand.add(deck.draw());
        dealerHand.add(deck.draw());
    }

    public void advanceTurn() {
        int checked = 0;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            checked++;
        } while (checked <= players.size()
                && (players.get(currentPlayerIndex).getHand().isStanding()
                || players.get(currentPlayerIndex).getHand().isBusted()));
    }

    public PlayerState currentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public List<PlayerState> players() {
        return Collections.unmodifiableList(players);
    }

    public boolean removePlayer(Long userId) {
        boolean removed = players.removeIf(player -> player.getUserId().equals(userId));
        if (removed) {
            normalizeCurrentPlayerIndex();
        }
        return removed;
    }

    public boolean removePlayersWithoutChips() {
        boolean removed = false;
        Iterator<PlayerState> iterator = players.iterator();
        while (iterator.hasNext()) {
            PlayerState player = iterator.next();
            if (player.getChips() <= 0) {
                iterator.remove();
                removed = true;
            }
        }
        if (removed) {
            normalizeCurrentPlayerIndex();
        }
        return removed;
    }

    public Hand dealerHand() {
        return dealerHand;
    }

    public Deck deck() {
        return deck;
    }

    public Long getTableId() {
        return tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public boolean isRoundActive() {
        return roundActive;
    }

    public void setRoundActive(boolean roundActive) {
        this.roundActive = roundActive;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public Long getNextRoundStart() {
        return nextRoundStart;
    }

    public void setNextRoundStart(Long nextRoundStart) {
        this.nextRoundStart = nextRoundStart;
    }

    public String getLastResultMessage() {
        return lastResultMessage;
    }

    public void setLastResultMessage(String lastResultMessage) {
        this.lastResultMessage = lastResultMessage;
    }

    private void normalizeCurrentPlayerIndex() {
        if (players.isEmpty()) {
            currentPlayerIndex = 0;
            return;
        }
        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }
    }
}
