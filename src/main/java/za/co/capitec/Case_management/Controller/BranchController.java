package za.co.capitec.Case_management.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> createBranch(@Valid @RequestBody CreateBranchRequest request) {
        log.info("==== Starting operation : create branch === ");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.createBranch(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> updateBranch(  @PathVariable UUID id, @Valid @RequestBody UpdateBranchRequest request) {
        log.info("==== Starting operation : update branch === ");
        return ResponseEntity.ok(
                branchService.updateBranch(id, request));
    }

    @GetMapping
    public ResponseEntity<List<Branch>> getAllBranches() {
        log.info("==== Starting operation : get all branch === ");
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Branch> getBranchById(@PathVariable UUID id) {
        log.info("==== Starting operation : getBranchBbyId === ");
        return ResponseEntity.ok(branchService.getBranchById(id));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Branch>> getActiveBranches() {
        log.info("==== Starting operation : getActiveBranches === ");
        return ResponseEntity.ok(branchService.getActiveBranches());
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> deactivateBranch( @PathVariable UUID id) {
        log.info("==== Starting operation : deactivateBranch === ");
        return ResponseEntity.ok(branchService.deactivateBranch(id));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Branch> activateBranch( @PathVariable UUID id) {
        log.info("==== Starting operation : activeBranches === ");
        return ResponseEntity.ok(branchService.activateBranch(id));
    }

}