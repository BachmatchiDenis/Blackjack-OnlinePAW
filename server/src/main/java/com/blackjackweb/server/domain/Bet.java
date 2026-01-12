package com.blackjackweb.server.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bets")
public class Bet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seat_id")
    private PlayerSeat seat;

    private int amount;

    protected Bet() {
    }

    public Bet(PlayerSeat seat, int amount) {
        this.seat = seat;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public PlayerSeat getSeat() {
        return seat;
    }

    public int getAmount() {
        return amount;
    }
}
