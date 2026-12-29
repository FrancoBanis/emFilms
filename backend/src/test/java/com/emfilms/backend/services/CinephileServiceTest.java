package com.emfilms.backend.services;

import com.emfilms.backend.dto.UserRegistrationDTO;
import com.emfilms.backend.dto.UserResponseDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Couple;
import com.emfilms.backend.exceptions.EmailException;
import com.emfilms.backend.repository.CinephileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CinephileServiceTest {

  @Mock
  CinephileRepository repository;
  @Mock
  PasswordEncoder encoder;
  @InjectMocks
  CinephileService service;

  private UserRegistrationDTO validDTO() {
    return new UserRegistrationDTO("Franco", "f@mail.com", "Abc123!x", "Abc123!x");
  }

  @Test
  void save_ok_hashesPassword() {
    when(repository.existsByEmail("f@mail.com")).thenReturn(false);
    when(encoder.encode("Abc123!x")).thenReturn("HASH");
    when(repository.save(any(Cinephile.class))).thenAnswer(inv -> inv.getArgument(0));
    Cinephile saved = service.save(validDTO());
    assertEquals("HASH", saved.getPassword());
    assertNotEquals("Abc123!x", saved.getPassword());
  }

  @Test
  void save_passwordDontMatch_throws() {
    var dto = new UserRegistrationDTO("Franco", "f@mail.com", "Abc123!x", "other");
    assertThrows(IllegalArgumentException.class, () -> service.save(dto));
    verify(encoder, never()).encode(any());
    verify(repository, never()).save(any());
  }

  @Test
  void save_duplicateEmail_throws() {
    UserRegistrationDTO dto = validDTO();
    when(repository.existsByEmail(dto.getEmail())).thenReturn(true);

    assertThrows(EmailException.class,
        () -> service.save(dto));

    verify(encoder, never()).encode(any());
    verify(repository, never()).save(any());
  }

  @Test
  void save_loadByUsername_notFound_throws() {
    when(repository.findByEmail("nobody@mail.com")).thenReturn(Optional.empty());

    assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("nobody@mail.com"));
  }

  @Test
  void save_loadUserByUsername_found_returnUser() {
    Cinephile franco = new Cinephile("franco", "f@mail.com", "HASH");
    when(repository.findByEmail("f@mail.com")).thenReturn(Optional.of(franco));

    UserDetails result = service.loadUserByUsername("f@mail.com");
    assertEquals("f@mail.com", result.getUsername());
  }

  @Test
  void getProfile_withCouple_returnsPartnerNickname() {
    Cinephile franco = new Cinephile("franco", "f@mail.com", "HASH");
    Cinephile emily = new Cinephile("emily", "e@mail.com", "HASH");
    ReflectionTestUtils.setField(franco, "idUser", 1L);
    Couple couple = new Couple();
    franco.setCouple(couple);
    when(repository.findById(1L)).thenReturn(Optional.of(franco));
    when(repository.findByCoupleAndIdUserNot(couple, 1L)).thenReturn(Optional.of(emily));
    UserResponseDTO result = service.getProfile(1L);
    assertEquals(franco.getNickName(), result.nickName());
    assertEquals("emily", result.coupleNickName());
  }

  @Test
  void getProfile_withoutCouple() {
    Cinephile franco = new Cinephile("franco", "f@mail.com", "HASH");
    ReflectionTestUtils.setField(franco, "idUser", 1L);
    when(repository.findById(1L)).thenReturn(Optional.of(franco));
    UserResponseDTO result = service.getProfile(1L);
    assertNull(result.coupleNickName());
    assertEquals("franco", result.nickName());
    verify(repository, never()).findByCoupleAndIdUserNot(any(), any());
  }
}
