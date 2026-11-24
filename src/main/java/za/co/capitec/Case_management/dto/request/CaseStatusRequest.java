package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import za.co.capitec.Case_management.cases.CaseStatus;

public record CaseStatusRequest(
        @NotNull
        CaseStatus status,


        @Size(max = 2000)
        String notes
) {}