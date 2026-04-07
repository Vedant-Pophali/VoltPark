package com.voltpark.identity.service;

import com.voltpark.identity.dto.AuthRequest;
import com.voltpark.identity.dto.AuthResponse;
import com.voltpark.identity.dto.UserRegistrationRequest;

public interface AuthService {
    
    AuthResponse register(UserRegistrationRequest request);

    AuthResponse login(AuthRequest request);
}
