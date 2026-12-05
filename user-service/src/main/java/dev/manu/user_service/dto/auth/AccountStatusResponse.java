package dev.manu.user_service.dto.auth;

import dev.manu.user_service.enums.UserStatus;

import java.util.UUID;

public record AccountStatusResponse(UUID userId, UserStatus status) {
}
