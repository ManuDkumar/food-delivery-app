package dev.manu.gateway.security;

import java.util.UUID;

public record AccountStatus(UUID userId, String status){
}
