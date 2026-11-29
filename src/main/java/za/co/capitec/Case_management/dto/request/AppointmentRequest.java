package za.co.capitec.Case_management.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AppointmentRequest{

        @JsonProperty("customerId")
        private UUID customerId;

        @JsonProperty("branchId")
        private  UUID branchId;

        @JsonProperty("province")
        private String province;

        @JsonProperty("appointmentDate")
        private LocalDate appointmentDate;

        @JsonProperty("startTime")
        private LocalTime startTime;

        @JsonProperty("serviceName")
        private String serviceName;

}
