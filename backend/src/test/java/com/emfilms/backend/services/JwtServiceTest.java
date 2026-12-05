package com.emfilms.backend.services;

import com.emfilms.backend.entities.Cinephile;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;


public class JwtServiceTest {
    private JwtService jwtService;
    private Cinephile franco;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey","only-test-secret-key-0123456789abcdef");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3_600_000L);
        franco = new Cinephile("Franco","f@mail.com","HASH");
    }
    @Test
    void generateToken_containsEmailAsSubject() {
        String token = jwtService.generateToken(franco);
        assertEquals("f@mail.com", jwtService.extractEmail(token));
    }
    @Test
    void isTokenValid_validToken_returnsTrue() {
        String token = jwtService.generateToken(franco);
        assertTrue(jwtService.isTokenValid(token,franco));
    }
    @Test
    void extractEmail_tamperedToken_throws() {
        String token = jwtService.generateToken(franco);
        String tampered = token.substring(0, token.length() - 2 ) + "xx";
        assertThrows(JwtException.class, () -> jwtService.extractEmail(tampered));
    }
    @Test
    void extractEmail_expiredToken_throws() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String token = jwtService.generateToken(franco);
        assertThrows(ExpiredJwtException.class, () -> jwtService.extractEmail(token));
    }
}
