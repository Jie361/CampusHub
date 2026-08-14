package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.common.result.Result;
import org.example.backend.dto.LoginRequest;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.service.UserService;
import org.example.backend.vo.LoginResponse;
import org.example.backend.vo.UserResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(final UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<UserResponse> register(@Valid @RequestBody final RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody final LoginRequest request) {
        return Result.success(userService.login(request));
    }
}
