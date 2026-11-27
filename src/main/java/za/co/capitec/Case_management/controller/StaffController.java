package za.co.capitec.Case_management.controller;

import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.service.StaffService;
import za.co.capitec.Case_management.staff.StaffRole;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Register a staff member
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponse> createStaff(
            @Valid @RequestBody RegisterStaffRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffService.createStaff(request));
    }

    // Get all staff
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StaffResponse>> getAllStaff() {

        return ResponseEntity.ok(staffService.getAllStaff());
    }

    // Get staff by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponse> getStaffById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                staffService.getStaffById(id)
        );
    }

    // Update staff role
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponse> updateRole(
            @PathVariable UUID id,
            @RequestParam StaffRole role) {

        return ResponseEntity.ok(
                staffService.updateStaffRole(id, role)
        );
    }

    // Enable or disable staff
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponse> updateStatus(
            @PathVariable UUID id,
            @RequestParam boolean enabled) {

        return ResponseEntity.ok(
                staffService.updateStaffStatus(id, enabled)
        );
    }
}
