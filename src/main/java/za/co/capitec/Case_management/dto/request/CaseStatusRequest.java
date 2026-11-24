package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.NotNull;
import za.co.capitec.Case_management.cases.CaseStatus;

public record CaseStatusRequest(
        @NotNull CaseStatus status,
        String notes
) {}