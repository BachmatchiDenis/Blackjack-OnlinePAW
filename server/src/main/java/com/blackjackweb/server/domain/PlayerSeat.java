package com.blackjackweb.server.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_seats")
public class PlayerSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    private GameTable table;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    private int positionIndex;

    protected PlayerSeat() {
    }

    public PlayerSeat(GameTable table, AppUser user, int positionIndex) {
        this.table = table;
        this.user = user;
        this.positionIndex = positionIndex;
    }

    public Long getId() {
        return id;
    }

    public GameTable getTable() {
        return table;
    }

    public AppUser getUser() {
        return user;
    }

    public int getPositionIndex() {
        return positionIndex;
    }
}
