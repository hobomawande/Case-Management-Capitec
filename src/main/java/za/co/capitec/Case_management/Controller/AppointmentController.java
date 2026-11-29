package za.co.capitec.Case_management.Controller;

import jakarta.validation.Valid;

import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.ILoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.request.UpdateAppointmentRequest;
import za.co.capitec.Case_management.dto.request.AppointmentsUpdate;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.Services.AppointmentService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService ){
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody AppointmentRequest request) {
        log.info("==== Starting operation : create appointment === ");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(request));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getAll() {
        log.info("==== Starting operation : get all appointments === ");
        return ResponseEntity.ok(
                appointmentService.getAllAppointments()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable UUID id) {
        log.info("==== Starting operation : get appointment by id === ");
        return ResponseEntity.ok(
                appointmentService.getAppointment(id)
        );
    }

    @GetMapping("/my-appointments/{customerId}")
    public ResponseEntity<List<AppointmentResponse>> getAllByCustomer(@PathVariable UUID customerId) {
        log.info("==== Starting operation : get all appointments of a user === ");
        return ResponseEntity.ok(
                appointmentService.getCustomerAppointments(
                        customerId
                )
        );
    }

    @PutMapping("/{customerId}")
    public void rescheduleAppointment(@PathVariable UUID customerId, @RequestBody UpdateAppointmentRequest appointmentRequest) {
        log.info("==== Starting operation : reschedule appointment === ");
                appointmentService.rescheduleAppointment(customerId, appointmentRequest);
    }


    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AppointmentResponse>> getByCustomer(@PathVariable UUID customerId) {
        log.info("==== Starting operation : getbycustomer appointment === ");
        return ResponseEntity.ok(
                appointmentService.getCustomerAppointments(
                        customerId
                )
        );
    }

    @PatchMapping("/cancel")
    public ResponseEntity<Void> cancel(@RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info("==== Starting operation : cancel appointment === ");
        appointmentService.cancelAppointment(appointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/delete")
    public ResponseEntity<Void> delete( @RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info("==== Starting operation : delete appointment === ");
        appointmentService.deleteAppointment(appointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/confirm")
    public ResponseEntity<Void> confirm(@RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info("==== Starting operation : confirm appointment === ");
        appointmentService.confirmAppointment(appointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/complete")
    public ResponseEntity<Void> complete( @RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info("==== Starting operation : complete appointment === ");
        appointmentService.completeAppointment(appointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/noshow")
    public ResponseEntity<Void> noshow(@RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info("==== Starting operation : no_show appointment === ");
        appointmentService.noshowAppointment(appointmentsUpdate);

        return ResponseEntity.noContent().build();
    }
}
