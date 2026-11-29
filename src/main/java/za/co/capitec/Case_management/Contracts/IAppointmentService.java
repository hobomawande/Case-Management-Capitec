package za.co.capitec.Case_management.Contracts;

import org.springframework.web.bind.annotation.RequestBody;
import za.co.capitec.Case_management.Appointment.Appointment;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.request.AppointmentsUpdate;
import za.co.capitec.Case_management.dto.request.UpdateAppointmentRequest;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface IAppointmentService {
     AppointmentResponse bookAppointment(AppointmentRequest request);
     List<AppointmentResponse> getAllAppointments();
     AppointmentResponse getAppointment(UUID id);
     List<AppointmentResponse> getCustomerAppointments(UUID customerId);
     void cancelAppointment(AppointmentsUpdate appointmentsUpdate);
     void deleteAppointment(@RequestBody AppointmentsUpdate appointmentsUpdate);
     void confirmAppointment(AppointmentsUpdate appointmentsUpdate);
     void noshowAppointment(AppointmentsUpdate appointmentsUpdate);
     void rescheduleAppointment(UUID id, UpdateAppointmentRequest request);
     void completeAppointment(AppointmentsUpdate appointmentsUpdate);
     void validateAppointmentTime(LocalDate date, LocalTime time) ;
     AppointmentResponse mapToResponse(Appointment a, CaseRecord c);
}
