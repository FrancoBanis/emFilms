package com.emfilms.backend.dto;

import java.time.Instant;

public record InvitationResponseDTO(Long id, String senderNickname, Instant createdAt, Instant expiresAt) {
}
