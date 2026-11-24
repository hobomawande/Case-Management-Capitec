package za.co.capitec.Case_management.dto.response;


import za.co.capitec.Case_management.cases.CaseStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CaseHistoryResponse(
        UUID id,
        CaseStatus oldStatus,
        CaseStatus newStatus,
        String notes,
        UUID updatedBy,
        String updatedByName,
        LocalDateTime createdAt
) {}