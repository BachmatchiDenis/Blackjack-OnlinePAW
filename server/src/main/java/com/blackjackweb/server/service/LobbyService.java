package com.blackjackweb.server.service;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.domain.GameTable;
import com.blackjackweb.server.domain.PlayerSeat;
import com.blackjackweb.server.dto.CreateTableRequest;
import com.blackjackweb.server.dto.JoinTableRequest;
import com.blackjackweb.server.dto.LobbyTableView;
import com.blackjackweb.server.repository.GameTableRepository;
import com.blackjackweb.server.repository.PlayerSeatRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LobbyService {
    private final GameTableRepository tableRepository;
    private final PlayerSeatRepository seatRepository;

    public LobbyService(GameTableRepository tableRepository, PlayerSeatRepository seatRepository) {
        this.tableRepository = tableRepository;
        this.seatRepository = seatRepository;
    }

    public List<LobbyTableView> listTables() {
        return tableRepository.findAll().stream()
                .map(table -> new LobbyTableView(
                        table.getId(),
                        table.getName(),
                        table.getMaxPlayers(),
                        table.getStatus().name(),
                        table.getSeats().size()
                ))
                .toList();
    }

    @Transactional
    public GameTable createTable(CreateTableRequest request) {
        GameTable table = new GameTable(request.name(), request.maxPlayers());
        tableRepository.save(table);
        return table;
    }

    @Transactional
    public PlayerSeat joinTable(JoinTableRequest request, AppUser user) {
        GameTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));
        if (table.getSeats().size() >= table.getMaxPlayers()) {
            throw new IllegalStateException("Table is full");
        }
        PlayerSeat seat = new PlayerSeat(table, user, table.getSeats().size());
        seatRepository.save(seat);
        return seat;
    }

    @Transactional
    public void leaveTable(Long tableId, AppUser user) {
        GameTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));
        PlayerSeat seat = seatRepository.findByTableAndUser(table, user)
                .orElse(null);
        if (seat == null) {
            return;
        }
        seatRepository.delete(seat);
        table.getSeats().remove(seat);
        if (table.getSeats().isEmpty()) {
            tableRepository.delete(table);
        }
    }
}
