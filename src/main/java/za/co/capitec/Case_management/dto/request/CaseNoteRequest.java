package za.co.capitec.Case_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CaseNoteRequest(

        @NotBlank
        @Size(max = 3000)
        String note

) {}