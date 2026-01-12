package com.blackjackweb.server.repository;

import com.blackjackweb.server.domain.GameTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameTableRepository extends JpaRepository<GameTable, Long> {
}
