package za.co.capitec.Case_management.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppointmentsUpdate {
    private  String appointmentId;
    private String userId;
}
