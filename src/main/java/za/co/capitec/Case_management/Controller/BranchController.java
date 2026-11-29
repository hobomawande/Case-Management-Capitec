package za.co.capitec.Case_management.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;
import za.co.capitec.Case_management.Services.BranchService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    // Create Branch
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> createBranch(
            @Valid @RequestBody CreateBranchRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.createBranch(request));
    }

    // Update Branch
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> updateBranch(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBranchRequest request) {

        return ResponseEntity.ok(
                branchService.updateBranch(id, request));
    }

    // Get all branches
    @GetMapping
    public ResponseEntity<List<Branch>> getAllBranches() {

        return ResponseEntity.ok(branchService.getAllBranches());
    }

    // Get Branch by ID
    @GetMapping("/{id}")
    public ResponseEntity<Branch> getBranchById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(branchService.getBranchById(id));
    }

    // Get active branches
    @GetMapping("/active")
    public ResponseEntity<List<Branch>> getActiveBranches() {

        return ResponseEntity.ok(branchService.getActiveBranches());
    }

    // Get branches by city
    @GetMapping("/city/{city}")
    public ResponseEntity<List<Branch>> getBranchesByCity(
            @PathVariable String city) {

        return ResponseEntity.ok(branchService.getBranchesByCity(city));
    }

    // Get branches by province
    @GetMapping("/province/{province}")
    public ResponseEntity<List<Branch>> getBranchesByProvince(
            @PathVariable String province) {

        return ResponseEntity.ok(branchService.getBranchesByProvince(province));
    }

    // Deactivate Branch
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> deactivateBranch(
            @PathVariable UUID id) {

        return ResponseEntity.ok(branchService.deactivateBranch(id));
    }

    // Activate Branch
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> activateBranch(
            @PathVariable UUID id) {

        return ResponseEntity.ok(branchService.activateBranch(id));
    }

    // Delete Branch
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBranch(
            @PathVariable UUID id) {

        branchService.deleteBranch(id);

        return ResponseEntity.noContent().build();
    }
}