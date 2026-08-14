package org.example.backend.service;

import org.example.backend.dto.LoginRequest;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserProfileUpdateRequest;
import org.example.backend.vo.CreditResponse;
import org.example.backend.vo.LoginResponse;
import org.example.backend.vo.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserResponse getUser(Integer userId);

    UserResponse getProfile(Integer userId);

    UserResponse updateProfile(Integer userId, UserProfileUpdateRequest request);

    CreditResponse getCredit(Integer userId);
}
