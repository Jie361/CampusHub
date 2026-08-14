package org.example.backend.service.impl;

import org.example.backend.common.result.CodeEnum;
import org.example.backend.dto.LoginRequest;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserProfileUpdateRequest;
import org.example.backend.entity.User;
import org.example.backend.entity.UserRole;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.CreditService;
import org.example.backend.service.UserService;
import org.example.backend.util.JwtUtil;
import org.example.backend.util.ResponseConverter;
import org.example.backend.vo.CreditResponse;
import org.example.backend.vo.LoginResponse;
import org.example.backend.vo.UserResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final CreditService creditService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(
            final UserMapper userMapper,
            final JwtUtil jwtUtil,
            final CreditService creditService) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.creditService = creditService;
    }

    @Override
    @Transactional
    public UserResponse register(final RegisterRequest request) {
        if (userMapper.findByStudentId(request.getStudentId()) != null) {
            throw new BusinessException(CodeEnum.STUDENT_AUTH_FAIL);
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()
                && userMapper.findByPhone(request.getPhone()) != null) {
            throw new BusinessException(CodeEnum.PHONE_EXIST);
        }
        User user = new User();
        user.setStudentId(request.getStudentId());
        user.setPhone(request.getPhone());
        user.setNickname(defaultNickname(request));
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setCreditScore(100);
        userMapper.insert(user);
        return ResponseConverter.toUserResponse(user);
    }

    @Override
    public LoginResponse login(final LoginRequest request) {
        User user = userMapper.findByStudentId(request.getAccount());
        if (user == null) {
            user = userMapper.findByPhone(request.getAccount());
        }
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(CodeEnum.ACCOUNT_PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(user.getUserId(), user.getRole());
        return new LoginResponse(token, jwtUtil.getExpirationSeconds(), ResponseConverter.toUserResponse(user));
    }

    @Override
    public UserResponse getUser(final Integer userId) {
        return ResponseConverter.toUserResponse(requireUser(userId));
    }

    @Override
    public UserResponse getProfile(final Integer userId) {
        return getUser(userId);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(final Integer userId, final UserProfileUpdateRequest request) {
        requireUser(userId);
        if ((request.getNickname() == null || request.getNickname().isBlank())
                && request.getAvatarUrl() == null) {
            return getUser(userId);
        }
        userMapper.updateProfile(userId, request.getNickname(), request.getAvatarUrl());
        return getUser(userId);
    }

    @Override
    public CreditResponse getCredit(final Integer userId) {
        User user = requireUser(userId);
        return new CreditResponse(user.getCreditScore(), creditService.calculateLevel(user.getCreditScore()));
    }

    private User requireUser(final Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(CodeEnum.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }

    private String defaultNickname(final RegisterRequest request) {
        if (request.getNickname() != null && !request.getNickname().isBlank()) {
            return request.getNickname();
        }
        return "同学" + request.getStudentId();
    }
}
