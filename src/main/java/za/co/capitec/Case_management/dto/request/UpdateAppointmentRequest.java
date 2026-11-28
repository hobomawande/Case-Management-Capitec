package za.co.capitec.Case_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class UpdateAppointmentRequest {
    @NotBlank
    private String serviceName;

    @NotBlank
    private LocalDate appointmentDate;

    @NotBlank
    private LocalTime startTime;

    @NotBlank
    private String userId;

}
