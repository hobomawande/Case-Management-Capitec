package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.NotNull;

public record CaseStatusRequest(
        @NotNull CaseStatus status,
        String notes
) {}