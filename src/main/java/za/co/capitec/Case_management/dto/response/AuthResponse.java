package za.co.capitec.Case_management.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        UUID staffId,
        String fullName,
        String email,
        String role
) {}
