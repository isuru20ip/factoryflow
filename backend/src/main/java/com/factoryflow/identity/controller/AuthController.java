package com.factoryflow.identity.controller;

import com.factoryflow.identity.dto.LoginRequest;
import com.factoryflow.identity.dto.RefreshRequest;
import com.factoryflow.identity.dto.RegisterRequest;
import com.factoryflow.identity.dto.TokenResponse;
import com.factoryflow.identity.dto.UserResponse;
import com.factoryflow.identity.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.factoryflow.identity.dto.UpdateMeRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse register(@Valid @RequestBody RegisterRequest request, jakarta.servlet.http.HttpServletResponse response) {
        TokenResponse tokenResponse = authService.register(request);
        com.factoryflow.identity.util.CookieUtils.setTokens(response, tokenResponse.accessToken(), tokenResponse.refreshToken());
        return tokenResponse;
    }

    @PostMapping("/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, jakarta.servlet.http.HttpServletResponse response) {
        TokenResponse tokenResponse = authService.login(request);
        com.factoryflow.identity.util.CookieUtils.setTokens(response, tokenResponse.accessToken(), tokenResponse.refreshToken());
        return tokenResponse;
    }

    @PostMapping("/auth/refresh")
    public TokenResponse refresh(@Valid @RequestBody(required = false) RefreshRequest request, jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse response) {
        String refreshToken = null;
        if (request != null && request.refreshToken() != null) {
            refreshToken = request.refreshToken();
        } else if (req.getCookies() != null) {
            refreshToken = java.util.Arrays.stream(req.getCookies())
                    .filter(c -> "refresh_token".equals(c.getName()))
                    .map(jakarta.servlet.http.Cookie::getValue)
                    .findFirst()
                    .orElse(null);
        }
        if (refreshToken == null) {
            throw new org.springframework.security.authentication.BadCredentialsException("No refresh token");
        }
        TokenResponse tokenResponse = authService.refresh(new RefreshRequest(refreshToken));
        com.factoryflow.identity.util.CookieUtils.setTokens(response, tokenResponse.accessToken(), tokenResponse.refreshToken());
        return tokenResponse;
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(jakarta.servlet.http.HttpServletResponse response) {
        com.factoryflow.identity.util.CookieUtils.clearTokens(response);
    }

    @GetMapping("/users/me")
    public UserResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }

    @PatchMapping("/users/me")
    public UserResponse updateMe(
            @Valid @RequestBody UpdateMeRequest request,
            Authentication authentication
    ) {
        return authService.updateMe(authentication.getName(), request);
    }
}
