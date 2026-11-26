package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.LoginRequest;
import com.nexaprint.backend.dto.request.RegisterRequest;
import com.nexaprint.backend.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}