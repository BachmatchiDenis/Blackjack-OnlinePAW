package com.blackjackweb.server.game;

import java.util.UUID;

public class PlayerState {
    private final String id = UUID.randomUUID().toString();
    private final Long userId;
    private final String username;
    private final Hand hand = new Hand();
    private String color;
    private int chips;
    private int bet;

    public PlayerState(Long userId, String username, int chips, String color) {
        this.userId = userId;
        this.username = username;
        this.chips = chips;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Hand getHand() {
        return hand;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getChips() {
        return chips;
    }

    public void setChips(int chips) {
        this.chips = chips;
    }

    public int getBet() {
        return bet;
    }

    public void placeBet(int amount) {
        this.bet = amount;
        this.chips -= amount;
    }

    public void credit(int amount) {
        this.chips += amount;
    }

    public void clearBet() {
        this.bet = 0;
    }
}
