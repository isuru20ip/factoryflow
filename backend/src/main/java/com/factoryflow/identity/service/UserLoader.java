package com.factoryflow.identity.service;

import com.factoryflow.exception.UnauthorizedException;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserLoader {

    private final UserRepository userRepository;

    public UserLoader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getActiveUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found."));

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is disabled.");
        }

        return user;
    }
}
