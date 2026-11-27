package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.*;

import java.util.UUID;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRequest(

        @NotNull
        UUID customerId,

        @NotNull
        UUID branchId,

        @NotBlank
        String province,

        @NotNull
        @FutureOrPresent
        LocalDate appointmentDate,

        @NotNull
        LocalTime startTime,

        @NotBlank
        @Size(max = 1000)
        String reason

) {}
