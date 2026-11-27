package com.emfilms.backend.controllers;


import com.emfilms.backend.repository.CinephileRepository;
import com.jayway.jsonpath.JsonPath;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    CinephileRepository repository;

    @Value("${jwt.secret}")
    private String secret;

    @BeforeEach
    void cleanDb() {
        repository.deleteAll();
    }

    private static final String VALID = """
            {"nickName":"Emily","email":"emily@mail.com",
            "password":"Abc123!x","confirmPassword":"Abc123!x"}""";
    private static final String INVALID = """
            {"nickName":"Emily","email":"emily@mail.com",
            "password":"Abc123!x","confirmPassword":"Abc123!"}""";
    private static final String LOGVALID = """
            {"email":"emily@mail.com",
            "password":"Abc123!x"
            }""";
    // Register
    @Test
    void register_ok_returns201() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists());

    }
    @Test
    void register_duplicateEmail_returns409() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(VALID));
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(jsonPath("$.message").value("Email already registered.")).andExpect(status().isConflict());
    }

    @Test
    void register_mismatchPassword_returns400() throws  Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(INVALID)).andExpect(jsonPath("$.message").value("Password don't match.")).andExpect(status().isBadRequest());

    }
    @Test
    void register_errorMail_return400() throws Exception {
        String LOG_ERROR_MAIL = """
            {"email":"emily12mail.com",
            "password":"Abc123!x"
            }""";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(LOG_ERROR_MAIL)).andExpect(status().isBadRequest());
    }
    // Log in
    @Test
    void login_ok_returns200() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated());
         mockMvc.perform(post("/api/auth/login")
                 .contentType(MediaType.APPLICATION_JSON)
                 .content(LOGVALID))
                 .andExpect(jsonPath("$.token").exists())
                 .andExpect(status().isOk());
    }
    @Test
    void login_emailNotExists_returns401() throws Exception {
        String LOG_EMAIL_NOT_EXISTS = """
            {"email":"emily12@mail.com",
            "password":"Abc123!x"
            }""";
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOG_EMAIL_NOT_EXISTS))
                .andExpect(status().isUnauthorized());
    }
    @Test
    void login_passwordMismatch_returns401() throws Exception {
        String LOG_MISS_PASSWORD = """
            {"email":"emily@mail.com",
            "password":"Abc123!"
            }""";
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOG_MISS_PASSWORD))
                .andExpect(status().isUnauthorized());
    }
    // Me
    @Test
    void me_ok_returns200() throws Exception {
        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.token");
        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("emily@mail.com"));
    }
    @Test
    void me_invalidToken_returns401() throws Exception {
        String token = "Im-not-token-valid";
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
    @Test
    void me_expiredToken_returns403() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID))
                .andExpect(status().isCreated());

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        String expired = Jwts.builder()
                .subject("emily@mail.com")
                .issuedAt(new Date(System.currentTimeMillis() - 7_200_000))
                .expiration(new Date(System.currentTimeMillis() -3_600_000)).signWith(key).compact();

        mockMvc.perform(get("/api/auth/me").header("Authorization","Bearer " + expired)).andExpect(status().isForbidden());
    }
}
