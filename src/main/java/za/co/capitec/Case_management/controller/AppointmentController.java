package za.co.capitec.Case_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.repository.AppointmentRepository;
import za.co.capitec.Case_management.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentRepository repository;

    @PostMapping
    public ResponseEntity<Appointment> book(
            @Valid @RequestBody AppointmentRequest request) {

        Appointment result =
                appointmentService.bookAppointment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(result);
    }

    @GetMapping("/{id}")
    public Appointment getById(@PathVariable UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment not found"));
    }

    @GetMapping("/customer/{customerId}")
    public List<Appointment> getCustomerAppointments(
            @PathVariable UUID customerId) {
        return repository.findByCustomerId(customerId);
    }

    @GetMapping
    public List<Appointment> getAll() {
        return repository.findAll();
    }
}
