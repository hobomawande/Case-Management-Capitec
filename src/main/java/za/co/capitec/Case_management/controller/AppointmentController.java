package za.co.capitec.Case_management.controller;

import jakarta.validation.OverridesAttribute;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.request.UpdateAppointmentRequest;
import za.co.capitec.Case_management.dto.request.UppointmentsUpdate;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.dto.response.AvailableSlotResponse;
import za.co.capitec.Case_management.service.AppointmentService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Autowired
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> book(
            @Valid @RequestBody AppointmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(request));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getAll() {

        return ResponseEntity.ok(
                appointmentService.getAllAppointments()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                appointmentService.getAppointment(id)
        );
    }

    @GetMapping("/my-appointments/{customerId}")
    public ResponseEntity<List<AppointmentResponse>> getAllByCustomer(@PathVariable UUID customerId) {

        return ResponseEntity.ok(
                appointmentService.getCustomerAppointments(
                        customerId
                )
        );
    }

    @PutMapping("/{customerId}")
    public void rescheduleAppointment(@PathVariable UUID customerId, @RequestBody UpdateAppointmentRequest appointmentRequest) {
                appointmentService.rescheduleAppointment(
                        customerId, appointmentRequest
                );
    }


    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AppointmentResponse>>
    getByCustomer(@PathVariable UUID customerId) {

        return ResponseEntity.ok(
                appointmentService.getCustomerAppointments(
                        customerId
                )
        );
    }

    @PatchMapping("/cancel/{id}")
    public ResponseEntity<Void> cancel(
            @PathVariable UUID id) {

        appointmentService.cancelAppointment(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/delete/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id) {

        appointmentService.deleteAppointment(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/confirm/{id}")
    public ResponseEntity<Void> confirm(@RequestBody UppointmentsUpdate uppointmentsUpdate) {

        appointmentService.confirmAppointment(uppointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/complete/{id}")
    public ResponseEntity<Void> complete( @RequestBody UppointmentsUpdate uppointmentsUpdate) {

        appointmentService.completeAppointment(uppointmentsUpdate);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/noshow/{id}")
    public ResponseEntity<Void> noshow(@RequestBody UppointmentsUpdate uppointmentsUpdate) {

        appointmentService.noshowAppointment(uppointmentsUpdate);

        return ResponseEntity.noContent().build();
    }
}
