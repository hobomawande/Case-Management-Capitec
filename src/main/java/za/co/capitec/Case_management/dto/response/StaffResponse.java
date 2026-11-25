package za.co.capitec.Case_management.dto.response;

import za.co.capitec.Case_management.staff.StaffRole;

import java.util.UUID;

public record StaffResponse(
        UUID id,
        String fullName,
        String email,
        StaffRole role,
        boolean enabled
) {}
