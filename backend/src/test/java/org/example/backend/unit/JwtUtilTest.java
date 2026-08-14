package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.example.backend.entity.UserRole;
import org.example.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;

class JwtUtilTest {

    @Test
    void generateAndParseToken() {
        JwtUtil jwtUtil = new JwtUtil("CampusHubTestJwtSecretForJwtUtilTest123456789", 7200);
        String token = jwtUtil.generateToken(12, UserRole.USER);

        assertEquals(12, jwtUtil.parseUserId(token));
        assertEquals(UserRole.USER, jwtUtil.parseRole(token));
    }

    @Test
    void invalidTokenCannotBeParsed() {
        JwtUtil jwtUtil = new JwtUtil("CampusHubTestJwtSecretForJwtUtilTest123456789", 7200);

        assertThrows(RuntimeException.class, () -> jwtUtil.parseUserId("not-a-valid-token"));
    }
}
