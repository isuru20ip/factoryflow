package com.factoryflow.security;

import com.factoryflow.exception.UnauthorizedException;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.service.UserLoader;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Spring Security {@link UserDetailsService} implementation.
 * Delegates user lookup and active-status checks to {@link UserLoader}
 * to avoid duplicating repository access logic.
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserLoader userLoader;

    public DatabaseUserDetailsService(UserLoader userLoader) {
        this.userLoader = userLoader;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user;
        try {
            user = userLoader.getActiveUser(username);
        } catch (UnauthorizedException ex) {
            // UsernameNotFoundException is required by the UserDetailsService contract
            throw new UsernameNotFoundException(ex.getMessage(), ex);
        }

        List<SimpleGrantedAuthority> authorities = user.getRoles()
                .stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name()))
                .toList();

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .disabled(!user.isActive())
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .authorities(authorities)
                .build();
    }
}