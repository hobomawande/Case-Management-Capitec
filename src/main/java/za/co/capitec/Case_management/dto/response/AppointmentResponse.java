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
        UUID serviceId,
        String bookingReference,
        UUID customerId,
        UUID slotId,
        String customerName,
        UUID branchId,
        String branchName,
        LocalDate appointmentDate,
        LocalTime startTime,
        String reason,
        String description,
        AppointmentStatus status,
        String caseNumber,
        String customerEmail,
        String customerPhone,
        String notes
) {}