package com.emfilms.backend.controllers;

import com.emfilms.backend.entities.Invitation;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
    private ResultActions received (String token) throws Exception {
        MockHttpServletRequestBuilder req = get("/api/invitations/received");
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
    @Test
    void getReceived_withoutToken_returns403() throws Exception {
        received(null).andExpect(status().isForbidden());
    }
    @Test
    void getReceived_receiverSeesInvitation () throws Exception {
        String emilyToken = register("Emily", "emily@mail.com");
        String francoToken = register("Franco", "franco@mail.com");
        invite(emilyToken,"franco@mail.com").andExpect(status().isOk());

        received(francoToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].senderNickname").value("Emily"));
    }
    @Test
    void getReceived_senderDoesNotSeeItsOwnInvitation() throws Exception {
        String emilyToken = register("Emily", "emily@mail.com");
        register("Franco","franco@mail.com");
        invite(emilyToken,"franco@mail.com").andExpect(status().isOk());
        received(emilyToken).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
    @Test
    void getReceived_expiredInvitationIsNotListed() throws Exception {
        String emilyToken = register("Emily", "emily@mail.com");
        String francoToken = register("Franco", "franco@mail.com");
        invite(emilyToken, "franco@mail.com").andExpect(status().isOk());

        Invitation inv = invitationRepository.findAll().get(0);
        inv.setExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));
        invitationRepository.save(inv);

        received(francoToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
