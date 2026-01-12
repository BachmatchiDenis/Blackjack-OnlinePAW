package com.blackjackweb.server.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "game_rounds")
public class GameRound {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    private GameTable table;

    private Instant startedAt = Instant.now();

    @Column(length = 2000)
    private String snapshot;

    protected GameRound() {
    }

    public GameRound(GameTable table, String snapshot) {
        this.table = table;
        this.snapshot = snapshot;
    }

    public Long getId() {
        return id;
    }

    public GameTable getTable() {
        return table;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public String getSnapshot() {
        return snapshot;
    }
}
