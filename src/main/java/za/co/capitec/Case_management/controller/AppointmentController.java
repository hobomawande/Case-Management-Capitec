package za.co.capitec.Case_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.service.AppointmentService;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200")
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

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AppointmentResponse>>
    getByCustomer(@PathVariable UUID customerId) {

        return ResponseEntity.ok(
                appointmentService.getCustomerAppointments(
                        customerId
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(
            @PathVariable UUID id) {

        appointmentService.cancelAppointment(id);

        return ResponseEntity.noContent().build();
    }
}
