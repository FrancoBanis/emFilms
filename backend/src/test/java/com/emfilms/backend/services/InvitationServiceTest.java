package com.emfilms.backend.services;

import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Couple;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import com.emfilms.backend.exceptions.InvalidInvitationExceptionHandler;
import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.InvitationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    private Cinephile emily;
    private Cinephile fran;

    @BeforeEach
    void setUp() {
        emily = new Cinephile("Emily", "e@mail.com", "x");
        fran = new Cinephile("Fran", "f@mail.com", "x");
        ReflectionTestUtils.setField(emily, "idUser", 1L);
        ReflectionTestUtils.setField(fran, "idUser", 2L);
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
        assertThrows(InvalidInvitationExceptionHandler.class, () -> service.send(fran, "f@mail.com"));
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void send_receiverWithCouple_throws() {
        fran.setCouple(new Couple());
        when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));
        assertThrows(InvalidInvitationExceptionHandler.class,
                () -> service.send(emily, "f@mail.com"));
        verify(invitationRepository, never()).save(any());
    }
    @Test
    void send_senderWithCouple_throws() {
        emily.setCouple(new Couple());
        when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));

        assertThrows(InvalidInvitationExceptionHandler.class,
                () -> service.send(emily, "f@mail.com"));
        verify(invitationRepository, never()).save(any());
    }
    @Test
    void send_threeRejections_throws() {
        when(cinephileRepository.findByEmail("f@mail.com")).thenReturn(Optional.of(fran));

        when(invitationRepository.countBySenderAndReceiverAndStatus(emily,fran,InvitationStatus.REJECTED)).thenReturn(3L);

        assertThrows(InvalidInvitationExceptionHandler.class, () -> service.send(emily, "f@mail.com"));

        verify(invitationRepository, never()).save(any());
    }
    @Test
    void getReceived_mapToDto () {
        Invitation inv = new Invitation(emily,fran);
        ReflectionTestUtils.setField(inv,"id", 10L);
        when(cinephileRepository.findById(2L)).thenReturn(Optional.of(fran));
        when(invitationRepository.findActiveReceived(eq(fran), eq(InvitationStatus.PENDING), any())).thenReturn(List.of(inv));

        List<InvitationResponseDTO> result = service.getReceived(2L);
        assertEquals(1, result.size());
        assertEquals("Emily", result.get(0).senderNickname());
    }
    @Test
    void reject_InvitationSuccessfullyRejected() {
        Invitation inv = new Invitation(emily,fran);
        ReflectionTestUtils.setField(inv, "id", 10L);

    }
}
