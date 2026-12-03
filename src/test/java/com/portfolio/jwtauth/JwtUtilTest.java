package com.portfolio.jwtauth;

import com.portfolio.jwtauth.security.JwtUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test
    void roundTripAndStableAcrossInstances() {
        String token = new JwtUtil(SECRET, 60_000).generateToken("alice", "ADMIN");
        JwtUtil other = new JwtUtil(SECRET, 60_000); // simulates restart
        assertTrue(other.validateToken(token));
        assertEquals("alice", other.extractUsername(token));
        assertEquals("ADMIN", other.extractRole(token));
    }

    @Test
    void rejectsTamperedExpiredAndWrongKeyTokens() {
        JwtUtil util = new JwtUtil(SECRET, 60_000);
        String token = util.generateToken("bob", "USER");
        assertFalse(util.validateToken(token + "x"));
        assertFalse(util.validateToken("garbage"));
        assertFalse(new JwtUtil(SECRET, -1000).validateToken(new JwtUtil(SECRET, -1000).generateToken("bob", "USER")));
        assertFalse(new JwtUtil("another-secret-another-secret-12345678", 60_000).validateToken(token));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil("short", 1000));
    }
}
