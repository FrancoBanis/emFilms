package com.emfilms.backend.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.dto.SendInvitationDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.services.InvitationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
  @Autowired
  private InvitationService invitationService;

  @PostMapping
  public ResponseEntity<Map<String, String>> send(
      @AuthenticationPrincipal Cinephile principal, @RequestBody @Valid SendInvitationDTO dto) {
    invitationService.send(principal, dto.email());
    return ResponseEntity.ok(Map.of("message", "If the user exists, they will receive the invitation."));
  }

  @GetMapping("/received")
  public List<InvitationResponseDTO> received(@AuthenticationPrincipal Cinephile principal) {
    return invitationService.getReceived(principal.getIdUser());
  }

  @PatchMapping("/{id}/accept")
  public ResponseEntity<Map<String, String>> accept(@AuthenticationPrincipal Cinephile principal,
      @PathVariable Long id) {
    invitationService.accept(principal.getIdUser(), id);
    return ResponseEntity.ok(Map.of("message", "Invitation accepted."));
  }

  @PatchMapping("/{id}/reject")
  public ResponseEntity<Map<String, String>> rejected(@AuthenticationPrincipal Cinephile principal,
      @PathVariable Long id) {
    invitationService.reject(principal.getIdUser(), id);
    return ResponseEntity.ok(Map.of("message", "Invitation rejected."));
  }
}
