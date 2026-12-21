package com.emfilms.backend.controllers;

import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.dto.SendInvitationDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.services.InvitationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    @Autowired
    private InvitationService invitationService;

    @PostMapping
    public ResponseEntity<Map<String , String>> send (
            @AuthenticationPrincipal Cinephile principal, @RequestBody @Valid SendInvitationDTO dto) {
        invitationService.send(principal,dto.email());
        return ResponseEntity.ok(Map.of("message","If the user exists, they will receive the invitation."));
    }
    @GetMapping("/received")
    public List<InvitationResponseDTO> received (@AuthenticationPrincipal Cinephile principal) {
        return invitationService.getReceived(principal.getIdUser());
    }
}
