package za.co.capitec.Case_management.dto.request;


import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UUID;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRequest(

        @NotNull
        UUID customerId,

        @NotNull
        UUID branchId,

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
