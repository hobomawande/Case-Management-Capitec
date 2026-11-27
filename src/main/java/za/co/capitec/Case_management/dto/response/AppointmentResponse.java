package za.co.capitec.Case_management.dto.response;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import za.co.capitec.Case_management.appointment.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID customerId,
        String customerName,
        UUID branchId,
        String branchName,
        LocalDate appointmentDate,
        LocalTime startTime,
        String reason,
        AppointmentStatus status,
        String appointmentReference,
        String province
){}