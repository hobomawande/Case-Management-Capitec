package za.co.capitec.Case_management.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.util.UUID;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRequest(

        @JsonProperty("customerId")
        UUID customerId,

        @JsonProperty("branchId")
        UUID branchId,

        @JsonProperty("province")
        String province,

        @JsonProperty("appointmentDate")
        LocalDate appointmentDate,

        @JsonProperty("startTime")
        LocalTime startTime,

        @JsonProperty("serviceName")
        String serviceName

) {}
