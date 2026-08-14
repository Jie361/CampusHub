package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.backend.dto.LoginRequest;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserProfileUpdateRequest;
import org.example.backend.entity.User;
import org.example.backend.entity.UserRole;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.CreditService;
import org.example.backend.service.impl.UserServiceImpl;
import org.example.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private CreditService creditService;

    @Test
    void registerCreatesUserWithDefaultCreditAndMaskedPhone() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setUserId(1);
            return 1;
        }).when(userMapper).insert(any(User.class));

        var response = service.register(registerRequest("20260001", "13800000000", "Alice"));

        assertEquals(1, response.getUserId());
        assertEquals("20260001", response.getStudentId());
        assertEquals("138****0000", response.getPhone());
        assertEquals(100, response.getCreditScore());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void duplicateStudentIdIsRejected() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        when(userMapper.findByStudentId("20260001")).thenReturn(sampleUser(1, "20260001", "13800000000"));

        assertThrows(BusinessException.class,
                () -> service.register(registerRequest("20260001", "13800000001", "Alice")));
    }

    @Test
    void duplicatePhoneIsRejected() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        when(userMapper.findByPhone("13800000000")).thenReturn(sampleUser(1, "20260001", "13800000000"));

        assertThrows(BusinessException.class,
                () -> service.register(registerRequest("20260002", "13800000000", "Bob")));
    }

    @Test
    void loginAcceptsStudentIdAndReturnsToken() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        User user = sampleUser(1, "20260001", "13800000000");
        user.setPasswordHash(new BCryptPasswordEncoder().encode("123456"));
        when(userMapper.findByStudentId("20260001")).thenReturn(user);
        when(jwtUtil.generateToken(1, UserRole.USER)).thenReturn("token");
        when(jwtUtil.getExpirationSeconds()).thenReturn(7200L);

        var response = service.login(loginRequest("20260001", "123456"));

        assertEquals("token", response.getToken());
        assertEquals(7200L, response.getExpiresIn());
        assertEquals("20260001", response.getUserInfo().getStudentId());
    }

    @Test
    void loginRejectsWrongPassword() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        User user = sampleUser(1, "20260001", "13800000000");
        user.setPasswordHash(new BCryptPasswordEncoder().encode("right-password"));
        when(userMapper.findByStudentId("20260001")).thenReturn(user);

        assertThrows(BusinessException.class, () -> service.login(loginRequest("20260001", "wrong-password")));
    }

    @Test
    void updateProfileNoopsWhenNoChangeProvided() {
        UserServiceImpl service = new UserServiceImpl(userMapper, jwtUtil, creditService);
        when(userMapper.findById(1)).thenReturn(sampleUser(1, "20260001", "13800000000"));

        var response = service.updateProfile(1, new UserProfileUpdateRequest());

        assertEquals("Student1", response.getNickname());
    }

    private RegisterRequest registerRequest(final String studentId, final String phone, final String nickname) {
        RegisterRequest request = new RegisterRequest();
        request.setStudentId(studentId);
        request.setPhone(phone);
        request.setNickname(nickname);
        request.setPassword("123456");
        return request;
    }

    private LoginRequest loginRequest(final String account, final String password) {
        LoginRequest request = new LoginRequest();
        request.setAccount(account);
        request.setPassword(password);
        return request;
    }

    private User sampleUser(final Integer userId, final String studentId, final String phone) {
        User user = new User();
        user.setUserId(userId);
        user.setStudentId(studentId);
        user.setPhone(phone);
        user.setNickname("Student" + userId);
        user.setRole(UserRole.USER);
        user.setCreditScore(100);
        return user;
    }
}
