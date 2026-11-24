package za.co.capitec.Case_management.dto.request;

import jakarta.validation.constraints.*;

public record CustomerRequest(

        @NotBlank
        @Size(max = 150)
        String fullName,

        @NotBlank
        @Email
        String email,

        @NotBlank
        String phone,

        String idNumber

) {}