package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.backend.security.AuthInterceptor;
import org.example.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class AuthInterceptorTest {

    private final AuthInterceptor interceptor = new AuthInterceptor(
            new JwtUtil("CampusHubTestJwtSecretForAuthInterceptor123456", 7200),
            new ObjectMapper());

    @ParameterizedTest
    @ValueSource(strings = {
        "/",
        "/index.html",
        "/favicon.svg",
        "/assets/index.js",
        "/login",
        "/register",
        "/profile",
        "/demand/list",
        "/order/list",
        "/review/42",
        "/notification"
    })
    void frontendRoutesAndAssetsArePublic(final String path) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void protectedApiStillRejectsMissingToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertTrue(response.getContentAsString().contains("401"));
    }
}
