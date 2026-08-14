package org.example.backend.controller;

import org.example.backend.common.result.Result;
import org.example.backend.dto.UserProfileUpdateRequest;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.UserService;
import org.example.backend.vo.CreditResponse;
import org.example.backend.vo.UserResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(final UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public Result<UserResponse> getUser(@PathVariable final Integer userId) {
        return Result.success(userService.getUser(userId));
    }

    @GetMapping("/profile")
    public Result<UserResponse> profile() {
        return Result.success(userService.getProfile(LoginUserContext.getUserId()));
    }

    @PutMapping("/profile")
    public Result<UserResponse> updateProfile(@RequestBody final UserProfileUpdateRequest request) {
        return Result.success(userService.updateProfile(LoginUserContext.getUserId(), request));
    }

    @GetMapping("/credit")
    public Result<CreditResponse> credit() {
        return Result.success(userService.getCredit(LoginUserContext.getUserId()));
    }
}
