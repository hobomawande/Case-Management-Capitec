package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.*;
import za.co.capitec.Case_management.cases.CasePriority;

import java.util.UUID;

public record CreateCaseRequest(

        @NotNull
        UUID customerId,

        UUID assignedToId,

        @NotNull
        CasePriority priority,

        @NotBlank
        @Size(max = 3000)
        String description

) {}