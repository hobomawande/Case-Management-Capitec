package za.co.capitec.Case_management.Controller;

import lombok.extern.slf4j.Slf4j;
import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.Services.StaffService;
import za.co.capitec.Case_management.Staff.StaffRole;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/Staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<StaffResponse> createStaff(@Valid @RequestBody RegisterStaffRequest request) {
        log.info("==== Starting operation : create user=== ");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffService.createStaff(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<List<StaffResponse>> getAllStaff() {
        log.info("==== Starting operation : get all users === ");
        return ResponseEntity.ok(staffService.getAllStaff());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<StaffResponse> getStaffById(@PathVariable UUID id) {
        log.info("==== Starting operation : getUserById === ");
        return ResponseEntity.ok(
                staffService.getStaffById(id)
        );
    }

    @PatchMapping("/role/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<StaffResponse> updateRole( @PathVariable UUID id, @RequestParam StaffRole role) {
        log.info("==== Starting operation : updateUserRole === ");
        return ResponseEntity.ok(
                staffService.updateStaffRole(id, role)
        );
    }

    @PatchMapping("/status/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<StaffResponse> updateStatus( @PathVariable UUID id, @RequestParam boolean enabled) {
        log.info("==== Starting operation : updateUserStatus=== ");
        return ResponseEntity.ok(
                staffService.updateStaffStatus(id, enabled)
        );
    }
}
