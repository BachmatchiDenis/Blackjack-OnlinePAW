package com.blackjackweb.server.repository;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.domain.GameTable;
import com.blackjackweb.server.domain.PlayerSeat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerSeatRepository extends JpaRepository<PlayerSeat, Long> {
    List<PlayerSeat> findByTable(GameTable table);

    Optional<PlayerSeat> findByTableAndUser(GameTable table, AppUser user);
}
