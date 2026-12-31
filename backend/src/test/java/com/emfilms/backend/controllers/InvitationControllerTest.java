package com.emfilms.backend.controllers;

import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.CoupleRepository;
import com.emfilms.backend.repository.InvitationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import static org.hamcrest.Matchers.nullValue;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
  @Autowired
  CoupleRepository coupleRepository;

  @BeforeEach
  void cleanDB() {
    invitationRepository.deleteAll();
    cinephileRepository.deleteAll();
    coupleRepository.deleteAll();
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
    if (token != null)
      req.header("Authorization", "Bearer " + token);
    return mockMvc.perform(req);
  }

  private ResultActions received(String token) throws Exception {
    MockHttpServletRequestBuilder req = get("/api/invitations/received");
    if (token != null)
      req.header("Authorization", "Bearer " + token);
    return mockMvc.perform(req);
  }

  private ResultActions respond(String token, Long id, String action) throws Exception {
    MockHttpServletRequestBuilder req = patch("/api/invitations/" + id + "/" + action);
    if (token != null)
      req.header("Authorization", "Bearer " + token);
    return mockMvc.perform(req);
  }

  private ResultActions me(String token) throws Exception {
    MockHttpServletRequestBuilder req = get("/api/auth/me");
    if (token != null)
      req.header("Authorization", "Bearer " + token);
    return mockMvc.perform(req);
  }

  @Test
  void send_ok_returns200AndSaves() throws Exception {
    String token = register("Franco", "franco@mail.com");
    register("Emily", "emily@mail.com");
    invite(token, "emily@mail.com").andExpect(status().isOk());
    assertEquals(1, invitationRepository.count());
  }

  @Test
  void send_unknowEmail_returns200AndSavesNothing() throws Exception {
    String token = register("Franco", "franco@mail.com");
    invite(token, "nobody@mail.com").andExpect(status().isOk());
    assertEquals(0, invitationRepository.count());
  }

  @Test
  void send_withoutToken_returns403() throws Exception {
    invite(null, "emily@mail.com").andExpect(status().isForbidden());
  }

  @Test
  void send_toSelf_returns400() throws Exception {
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
    invite(token, "emily@mail.com").andExpect(status().isOk());
    invite(token, "emily@mail.com").andExpect(status().isOk());
    assertEquals(1, invitationRepository.count());
  }

  @Test
  void getReceived_withoutToken_returns403() throws Exception {
    received(null).andExpect(status().isForbidden());
  }

  @Test
  void getReceived_receiverSeesInvitation() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());

    received(francoToken)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].senderNickname").value("Emily"));
  }

  @Test
  void getReceived_senderDoesNotSeeItsOwnInvitation() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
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

  @Test
  void accept_withoutToken_returns403() throws Exception {
    respond(null, 1L, "accept").andExpect(status().isForbidden());
  }

  @Test
  void reject_withoutToken_returns403() throws Exception {
    respond(null, 1L, "reject").andExpect(status().isForbidden());
  }

  @Test
  void accept_ok_createsCoupleForBoth() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long invId = invitationRepository.findAll().get(0).getId();

    respond(francoToken, invId, "accept").andExpect(status().isOk());

    Cinephile emily = cinephileRepository.findByEmail("emily@mail.com").orElseThrow();
    Cinephile franco = cinephileRepository.findByEmail("franco@mail.com").orElseThrow();

    assertNotNull(emily.getCouple());
    assertEquals(emily.getCouple().getId(), franco.getCouple().getId());
    assertEquals(InvitationStatus.ACCEPTED, invitationRepository.findById(invId).orElseThrow().getStatus());
  }

  @Test
  void reject_ok_marksRejected() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long invId = invitationRepository.findAll().get(0).getId();

    respond(francoToken, invId, "reject").andExpect(status().isOk());

    assertEquals(InvitationStatus.REJECTED, invitationRepository.findById(invId).orElseThrow().getStatus());
  }

  @Test
  void accept_someoneElsesInvitation_returns404() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long invId = invitationRepository.findAll().get(0).getId();

    respond(emilyToken, invId, "accept").andExpect(status().isNotFound());
  }

  @Test
  void threeRejection_blockFourthInvitation() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    for (int i = 0; i < 3; i++) {
      invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
      Long actualId = invitationRepository.findByReceiverAndStatusOrderByCreatedAtDesc(
          cinephileRepository.findByEmail("franco@mail.com").orElseThrow(),
          InvitationStatus.PENDING).get(0).getId();
      respond(francoToken, actualId, "reject").andExpect(status().isOk());
    }
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    assertEquals(3,invitationRepository.count());
  }

  @Test
  void accept_byUnrelatedUser_returns404() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    register("Franco", "franco@mail.com");
    String cypherToken = register("cypher", "cypher@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long invId = invitationRepository.findAll().get(0).getId();

    respond(cypherToken, invId, "accept").andExpect(status().isNotFound());

    assertEquals(0, coupleRepository.count());
  }

  @Test
  void accept_twice_returns400() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long invId = invitationRepository.findAll().get(0).getId();
    respond(francoToken, invId, "accept").andExpect(status().isOk());
    respond(francoToken, invId, "accept").andExpect(status().isNotFound());
  }

  @Test
  void cancel_pending_invitations() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    String rupertToken = register("Rupert", "rupert@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());
    Long idAccepted = invitationRepository.findAll().get(0).getId();
    invite(rupertToken, "franco@mail.com").andExpect(status().isOk());

    respond(francoToken, idAccepted, "accept").andExpect(status().isOk());
    Long idCanceled = invitationRepository.findAll().stream().map(Invitation::getId)
        .filter(id -> !id.equals(idAccepted)).findFirst().orElseThrow();
    assertEquals(InvitationStatus.ACCEPTED, invitationRepository.findById(idAccepted).orElseThrow().getStatus());
    assertEquals(InvitationStatus.CANCELLED, invitationRepository.findById(idCanceled).orElseThrow().getStatus());
    assertNotNull(cinephileRepository.findByEmail("franco@mail.com").orElseThrow().getCouple());
    assertNull(cinephileRepository.findByEmail("rupert@mail.com").orElseThrow().getCouple());
  }

  @Test
  void expired_invitation() throws Exception {
    String emilyToken = register("Emily", "emily@mail.com");
    String francoToken = register("Franco", "franco@mail.com");
    invite(emilyToken, "franco@mail.com").andExpect(status().isOk());

    Invitation inv = invitationRepository.findAll().get(0);
    ReflectionTestUtils.setField(inv, "expiresAt", Instant.now().minus(3, ChronoUnit.DAYS));
    invitationRepository.save(inv);
    respond(francoToken, inv.getId(), "accept").andExpect(status().isNotFound());
    assertEquals(0, coupleRepository.count());
  }

  @Test
  void me_withCouple() throws Exception {
    String emilyToken = register("emily", "emily@mail.com");
    String francoToken = register("franco", "franco@mail.com");
    invite(francoToken, "emily@mail.com").andExpect(status().isOk());
    Long idAccepted = invitationRepository.findAll().get(0).getId();
    respond(emilyToken, idAccepted, "accept").andExpect(status().isOk());
    me(emilyToken).andExpect(status().isOk())
        .andExpect(jsonPath("$.coupleNickName").value("franco"));
    me(francoToken).andExpect(status().isOk())
        .andExpect(jsonPath("$.coupleNickName").value("emily"));
  }

  @Test
  void me_withoutCouple() throws Exception {
    String francoToken = register("franco", "franco@mail.com");
    String emilyToken = register("emily", "emily@mail.com");
    invite(francoToken, "emily@mail.com").andExpect(status().isOk());
    Long idRejected = invitationRepository.findAll().get(0).getId();
    respond(emilyToken, idRejected, "reject").andExpect(status().isOk());
    me(francoToken).andExpect(status().isOk()).andExpect(jsonPath("$.coupleNickName").value(nullValue()));
    me(emilyToken).andExpect(status().isOk()).andExpect(jsonPath("$.coupleNickName").value(nullValue()));
  }
}
