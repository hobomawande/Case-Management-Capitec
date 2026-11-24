package za.co.capitec.Case_management.dto.response;

import za.co.capitec.Case_management.cases.CasePriority;
import za.co.capitec.Case_management.cases.CaseStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CaseResponse(
        UUID id,
        String caseNumber,
        UUID customerId,
        String customerName,
        UUID appointmentId,
        UUID assignedToId,
        String assignedToName,
        CasePriority priority,
        CaseStatus status,
        String description,
        String resolution,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime closedAt
) {}