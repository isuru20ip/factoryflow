package com.factoryflow.identity.service;

import com.factoryflow.identity.dto.LoginRequest;
import com.factoryflow.identity.dto.RefreshRequest;
import com.factoryflow.identity.dto.RegisterRequest;
import com.factoryflow.identity.dto.TokenResponse;
import com.factoryflow.identity.dto.UserResponse;

import com.factoryflow.identity.dto.UpdateMeRequest;

public interface AuthService {

    TokenResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(RefreshRequest request);

    UserResponse me(String username);

    UserResponse updateMe(String username, UpdateMeRequest request);
}