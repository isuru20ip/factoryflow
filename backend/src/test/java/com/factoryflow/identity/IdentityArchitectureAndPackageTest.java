package com.factoryflow.identity;

import com.factoryflow.config.SecurityConfig;
import com.factoryflow.identity.controller.AuthController;
import com.factoryflow.identity.dto.LoginRequest;
import com.factoryflow.identity.dto.RefreshRequest;
import com.factoryflow.identity.dto.RegisterRequest;
import com.factoryflow.identity.dto.TokenResponse;
import com.factoryflow.identity.dto.UserResponse;
import com.factoryflow.identity.repository.RoleRepository;
import com.factoryflow.identity.repository.UserRepository;
import com.factoryflow.identity.service.AuthService;
import com.factoryflow.identity.service.AuthServiceImpl;
import com.factoryflow.security.DatabaseUserDetailsService;
import com.factoryflow.security.JwtAuthenticationFilter;
import com.factoryflow.security.JwtService;
import com.factoryflow.security.SecurityProblemSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class IdentityArchitectureAndPackageTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Verify all identity, security, config, service, controller, and repository beans are loaded")
    void verifyBeansAndPackagesLoaded() {
        assertThat(applicationContext.getBean(SecurityConfig.class)).isNotNull();
        assertThat(applicationContext.getBean(AuthController.class)).isNotNull();
        assertThat(applicationContext.getBean(AuthService.class)).isInstanceOf(AuthServiceImpl.class);
        assertThat(applicationContext.getBean(UserRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(RoleRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(JwtService.class)).isNotNull();
        assertThat(applicationContext.getBean(JwtAuthenticationFilter.class)).isNotNull();
        assertThat(applicationContext.getBean(DatabaseUserDetailsService.class)).isNotNull();
        assertThat(applicationContext.getBean(SecurityProblemSupport.class)).isNotNull();
    }

    @Test
    @DisplayName("Verify DTO records can be instantiated and hold correct values")
    void verifyDtoRecords() {
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");
        assertThat(loginRequest.username()).isEqualTo("testuser");
        assertThat(loginRequest.password()).isEqualTo("password123");

        RefreshRequest refreshRequest = new RefreshRequest("token_123");
        assertThat(refreshRequest.refreshToken()).isEqualTo("token_123");

        TokenResponse tokenResponse = TokenResponse.bearer("access_token", "refresh_token", 3600L);
        assertThat(tokenResponse.accessToken()).isEqualTo("access_token");
        assertThat(tokenResponse.refreshToken()).isEqualTo("refresh_token");
        assertThat(tokenResponse.tokenType()).isEqualTo("Bearer");
        assertThat(tokenResponse.expiresIn()).isEqualTo(3600L);
    }
}
