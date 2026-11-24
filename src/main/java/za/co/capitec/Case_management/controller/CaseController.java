package za.co.capitec.Case_management.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.dto.request.CaseStatusRequest;
import za.co.capitec.Case_management.dto.response.CaseResponse;
import za.co.capitec.Case_management.repository.CaseRepository;
import za.co.capitec.Case_management.service.CaseManagementService;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
public class CaseController {

    private final CaseRepository repository;
    private final CaseManagementService service;

    @GetMapping
    public List<CaseRecord> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public CaseRecord getById(@PathVariable UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Case not found"));
    }

    @GetMapping("/number/{number}")
    public CaseRecord getByNumber(
            @PathVariable String number) {
        return repository.findByCaseNumber(number)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Case not found"));
    }

    @GetMapping("/customer/{customerId}")
    public List<CaseRecord> getByCustomer(
            @PathVariable UUID customerId) {
        return repository.findByCustomerId(customerId);
    }

    @PatchMapping("/{id}/status")
    public CaseResponse updateStatus(
            @PathVariable UUID id,
            @RequestBody CaseStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID staffId = UUID.fromString(
                jwt.getSubject()
        );

        return service.updateStatus(
                id,
                request.status(),
                request.notes(),
                staffId
        );
    }
}
