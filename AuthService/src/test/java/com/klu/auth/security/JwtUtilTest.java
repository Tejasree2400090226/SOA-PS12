package com.klu.auth.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtUtil.generateToken("student", "STUDENT");

        assertNotNull(token);
        assertEquals("student", jwtUtil.extractUsername(token));
        assertEquals("STUDENT", jwtUtil.extractRole(token));
        assertTrue(jwtUtil.validateToken(token, "student"));
        assertFalse(jwtUtil.validateToken(token, "admin"));
    }
}