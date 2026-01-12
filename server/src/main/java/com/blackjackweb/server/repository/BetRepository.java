package com.blackjackweb.server.repository;

import com.blackjackweb.server.domain.Bet;
import com.blackjackweb.server.domain.PlayerSeat;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findBySeat(PlayerSeat seat);
}
