package org.example.backend.security;

import org.example.backend.entity.UserRole;

public final class LoginUserContext {

    private static final ThreadLocal<LoginUser> CURRENT_USER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(final LoginUser loginUser) {
        CURRENT_USER.set(loginUser);
    }

    public static LoginUser get() {
        return CURRENT_USER.get();
    }

    public static Integer getUserId() {
        LoginUser loginUser = CURRENT_USER.get();
        return loginUser == null ? null : loginUser.userId();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }

    public record LoginUser(Integer userId, UserRole role) {
    }
}
