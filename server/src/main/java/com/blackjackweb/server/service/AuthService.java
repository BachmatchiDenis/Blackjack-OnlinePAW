package com.blackjackweb.server.service;

import com.blackjackweb.server.domain.AppUser;
import com.blackjackweb.server.dto.LoginRequest;
import com.blackjackweb.server.repository.AppUserRepository;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AppUserRepository userRepository;

    public AuthService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AppUser login(LoginRequest request) {
        Optional<AppUser> maybeUser = userRepository.findByUsername(request.username());
        if (maybeUser.isPresent()) {
            AppUser existing = maybeUser.get();
            if (!Objects.equals(existing.getColor(), request.color())) {
                existing.setColor(request.color());
                userRepository.save(existing);
            }
            return existing;
        }
        AppUser user = new AppUser(request.username(), request.password());
        user.setChips(AppUser.STARTING_CHIPS);
        user.setColor(request.color());
        return userRepository.save(user);
    }
}
