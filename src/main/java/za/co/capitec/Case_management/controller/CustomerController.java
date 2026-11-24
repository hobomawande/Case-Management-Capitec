package za.co.capitec.Case_management.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.customer.Customer;
import za.co.capitec.Case_management.dto.request.CustomerRequest;
import za.co.capitec.Case_management.service.CustomerService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(
            @Valid @RequestBody CustomerRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Customer> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable UUID id) {
        return service.findById(id);
    }
}