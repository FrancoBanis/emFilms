package com.emfilms.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SendInvitationDTO(@NotBlank @Email String email) {
}
