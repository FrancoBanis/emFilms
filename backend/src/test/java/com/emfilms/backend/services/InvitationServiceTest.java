package com.emfilms.backend.services;

import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Couple;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import com.emfilms.backend.exceptions.InvalidInvitationException;
import com.emfilms.backend.exceptions.InvitationNotFoundException;
import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.CoupleRepository;
import com.emfilms.backend.repository.InvitationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvitationServiceTest {
  @Mock
  InvitationRepository invitationRepository;
  @Mock
  CinephileRepository cinephileRepository;
  @InjectMocks
  InvitationService service;
  @Mock
  CoupleRepository coupleRepository;
  private Cinephile emily;
  private Cinephile fran;

  @BeforeEach
  void setUp() {
    emily = new Cinephile("Emily", "e@mail.com", "x");
    fran = new Cinephile("Fran", "f@mail.com", "x");
    ReflectionTestUtils.setField(emily, "idUser", 1L);
    ReflectionTestUtils.setField(fran, "idUser", 2L);
  }

  private Invitation pendingFromFrancoToEmily() {
    Invitation inv = new Invitation(fran, emily);
    when(invitationRepository.findById(10L)).thenReturn(Optional.of(inv));
    return inv;
  }

  @Test
  void send_ok_savesInvitation() {
    when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));
    service.send(emily, "f@mail.com");
    verify(invitationRepository).save(any(Invitation.class));
  }

  @Test
  void send_toSelf_throws() {
    when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));
    assertThrows(InvalidInvitationException.class, () -> service.send(fran, "f@mail.com"));
    verify(invitationRepository, never()).save(any());
  }

  @Test
  void send_receiverWithCouple_throws() {
    fran.setCouple(new Couple());
    when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));
    assertThrows(InvalidInvitationException.class,
        () -> service.send(emily, "f@mail.com"));
    verify(invitationRepository, never()).save(any());
  }

  @Test
  void send_senderWithCouple_throws() {
    emily.setCouple(new Couple());
    when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));

    assertThrows(InvalidInvitationException.class,
        () -> service.send(emily, "f@mail.com"));
    verify(invitationRepository, never()).save(any());
  }

  @Test
  void send_threeRejections_throws() {
    when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));

    when(invitationRepository.countBySenderAndReceiverAndStatus(emily, fran, InvitationStatus.REJECTED)).thenReturn(3L);

    assertThrows(InvalidInvitationException.class, () -> service.send(emily, "f@mail.com"));

    verify(invitationRepository, never()).save(any());
  }

  @Test
  void getReceived_mapToDto() {
    Invitation inv = new Invitation(emily, fran);
    ReflectionTestUtils.setField(inv, "id", 10L);
    when(cinephileRepository.findById(2L)).thenReturn(Optional.of(fran));
    when(invitationRepository.findActiveReceived(eq(fran), eq(InvitationStatus.PENDING), any()))
        .thenReturn(List.of(inv));

    List<InvitationResponseDTO> result = service.getReceived(2L);
    assertEquals(1, result.size());
    assertEquals("Emily", result.get(0).senderNickname());
  }

  @Test
  void reject_ok_marksRejected() {
    Invitation inv = pendingFromFrancoToEmily();
    service.reject(1L, 10L);
    assertEquals(InvitationStatus.REJECTED, inv.getStatus());
    verifyNoInteractions(coupleRepository);
  }

  @Test
  void reject_notTheReceiver_throws() {
    Invitation inv = pendingFromFrancoToEmily();
    assertThrows(InvitationNotFoundException.class, () -> service.reject(2L, 10L));
    assertEquals(InvitationStatus.PENDING, inv.getStatus());
  }

  @Test
  void reject_expired_throws() {
    Invitation inv = pendingFromFrancoToEmily();
    ReflectionTestUtils.setField(inv, "expiresAt", Instant.now().minus(1, ChronoUnit.DAYS));
    assertThrows(InvitationNotFoundException.class, () -> service.reject(2L, 10L));
  }

  @Test
  void reject_alreadyAnswered_throws() {
    Invitation inv = pendingFromFrancoToEmily();
    inv.setStatus(InvitationStatus.ACCEPTED);
    assertThrows(InvitationNotFoundException.class, () -> service.reject(1L, 10L));
  }

  @Test
  void reject_unknownId_throws() {
    when(invitationRepository.findById(99L)).thenReturn(Optional.empty());
    assertThrows(InvitationNotFoundException.class, () -> service.reject(1L, 99L));

  }

  @Test
  void accept_ok_createsCoupleAndCancelsOthers() {
    Invitation inv = pendingFromFrancoToEmily();
    Couple couple = new Couple();
    when(coupleRepository.save(any(Couple.class))).thenReturn(couple);

    service.accept(1L, 10L);

    assertSame(couple, emily.getCouple());
    assertSame(couple, fran.getCouple());
    assertEquals(InvitationStatus.ACCEPTED, inv.getStatus());
    verify(invitationRepository).cancelPendingOf(List.of(fran, emily),
        InvitationStatus.PENDING,
        InvitationStatus.CANCELLED);
  }

  @Test
  void accept_senderAlreadyHasCouple_throws() {
    pendingFromFrancoToEmily();
    emily.setCouple(new Couple());

    assertThrows(InvalidInvitationException.class, () -> service.accept(1L, 10L));
    verify(coupleRepository, never()).save(any());
    assertNull(fran.getCouple());
  }

  @Test
  void accept_notTheReceiver_throws() {
    Invitation inv = pendingFromFrancoToEmily();
    assertThrows(InvitationNotFoundException.class, () -> service.accept(2L, 10L));
    assertEquals(InvitationStatus.PENDING, inv.getStatus());
    assertNull(emily.getCouple());
    assertNull(fran.getCouple());
    verify(coupleRepository, never()).save(any());
  }

}
