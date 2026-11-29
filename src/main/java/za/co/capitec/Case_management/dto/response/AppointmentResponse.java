package za.co.capitec.Case_management.dto.response;


import za.co.capitec.Case_management.Appointment.AppointmentStatus;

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