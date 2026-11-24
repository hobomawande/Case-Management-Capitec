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

        @NotNull
        UUID serviceId,

        @NotNull
        UUID slotId,

        @NotBlank
        String customerName,

        @NotBlank
        @Email
        String customerEmail,

        @NotBlank
        String customerPhone,

        @NotNull
        @FutureOrPresent
        LocalDate appointmentDate,

        @NotNull
        LocalTime startTime,

        @NotBlank
        String reason,

        @NotBlank
        @Size(max = 1000)
        String description

) {}
