package com.emfilms.backend.controllers;

import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.InvitationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class InvitationControllerTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    CinephileRepository cinephileRepository;
    @Autowired
    InvitationRepository invitationRepository;

    @BeforeEach
    void cleanDB() {
        invitationRepository.deleteAll();
        cinephileRepository.deleteAll();
    }

    private String register(String nick, String email) throws Exception {
        String json = """
                {"nickName":"%s","email":"%s",
                 "password":"Abc123!x","confirmPassword":"Abc123!x"}""".formatted(nick, email);
        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private ResultActions invite(String token, String email) throws Exception {
        MockHttpServletRequestBuilder req = post("/api/invitations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\"}");
        if (token != null) req.header("Authorization", "Bearer " + token);
        return mockMvc.perform(req);
    }

    @Test
    void send_ok_returns200AndSaves() throws Exception {
        String token = register("Franco", "franco@mail.com");
        register("Emily", "emily@mail.com");
        invite(token,"emily@mail.com").andExpect(status().isOk());
        assertEquals(1,invitationRepository.count());
    }
    @Test
    void send_unknowEmail_returns200AndSavesNothing () throws Exception {
        String token = register("Franco", "franco@mail.com");
        invite(token,"nobody@mail.com").andExpect(status().isOk());
        assertEquals(0,  invitationRepository.count());
    }
    @Test
    void send_withoutToken_returns403() throws Exception {
        invite(null, "emily@mail.com").andExpect(status().isForbidden());
    }
    @Test
    void send_toSelf_returns400() throws  Exception {
        String token = register("Franco", "franco@mail.com");
        invite(token, "franco@mail.com").andExpect(status().isBadRequest());
    }
    @Test
    void send_invalidEmail_returns400() throws Exception {
        String token = register("Franco", "franco@mail.com");
        invite(token, "Invalid").andExpect(status().isBadRequest());
    }
    @Test
    void send_duplicatePending_returns400() throws Exception {
        String token = register("Franco", "franco@mail.com");
        register("Emily", "emily@mail.com");
        invite(token,"emily@mail.com").andExpect(status().isOk());
        invite(token, "emily@mail.com").andExpect(status().isBadRequest());
    }

}
