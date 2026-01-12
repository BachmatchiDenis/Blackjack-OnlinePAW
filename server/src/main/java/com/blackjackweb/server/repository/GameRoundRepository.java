package com.blackjackweb.server.repository;

import com.blackjackweb.server.domain.GameRound;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRoundRepository extends JpaRepository<GameRound, Long> {
}
