package com.factoryflow.identity.service;

import com.factoryflow.exception.ConflictException;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.exception.UnauthorizedException;
import com.factoryflow.identity.dto.LoginRequest;
import com.factoryflow.identity.dto.RefreshRequest;
import com.factoryflow.identity.dto.RegisterRequest;
import com.factoryflow.identity.dto.TokenResponse;
import com.factoryflow.identity.dto.UpdateMeRequest;
import com.factoryflow.identity.dto.UserResponse;
import com.factoryflow.identity.entity.Role;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.entity.enums.RoleName;
import com.factoryflow.identity.repository.RoleRepository;
import com.factoryflow.identity.repository.UserRepository;
import com.factoryflow.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public TokenResponse register(RegisterRequest request) {
        String username = normalize(request.username());
        String email = normalize(request.email());

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username is already taken.");
        }

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered.");
        }

        RoleName roleName = RoleName.valueOf(request.role().name());

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Requested role does not exist."));

        User user = User.create(
                username,
                email,
                passwordEncoder.encode(request.password())
        );

        user.addRole(role);

        User savedUser = userRepository.save(user);

        return issueTokens(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String username = normalize(request.username());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, request.password())
        );

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials."));

        return issueTokens(user);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse refresh(RefreshRequest request) {
        String username = jwtService.getUsernameFromRefreshToken(request.refreshToken());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid."));

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is disabled.");
        }

        return issueTokens(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse me(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles()
                        .stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()),
                user.isActive(),
                user.getCreatedAt()
        );
    }

    @Override
    public UserResponse updateMe(String username, UpdateMeRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        // Verify current password
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect.");
        }

        boolean updated = false;

        if (request.email() != null && !request.email().isBlank()) {
            String newEmail = normalize(request.email());
            if (!newEmail.equals(user.getEmail())) {
                if (userRepository.existsByEmail(newEmail)) {
                    throw new ConflictException("Email is already registered.");
                }
                user.updateEmail(newEmail);
                updated = true;
            }
        }

        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            user.updatePassword(passwordEncoder.encode(request.newPassword()));
            updated = true;
        }

        if (!updated) {
            throw new com.factoryflow.exception.BadRequestException("No changes provided.");
        }

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRoles()
                        .stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()),
                savedUser.isActive(),
                savedUser.getCreatedAt()
        );
    }

    private TokenResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        long expiresIn = jwtService.getAccessExpirationMs() / 1000;

        return TokenResponse.bearer(accessToken, refreshToken, expiresIn);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }
}
