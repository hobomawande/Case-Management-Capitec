package za.co.capitec.Case_management.Controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CaseController {

//    private final CaseManagementService caseService;
//
//    @PostMapping
//    public ResponseEntity<CaseResponse> create( @Valid @RequestBody CreateCaseRequest request) {
//
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(caseService.createCase(request));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<CaseResponse>> getAll() {
//
//        return ResponseEntity.ok(
//                caseService.getAllCases()
//        );
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<CaseResponse> getById(
//            @PathVariable UUID id) {
//
//        return ResponseEntity.ok(
//                caseService.getCase(id)
//        );
//    }
//
//    @GetMapping("/number/{number}")
//    public ResponseEntity<CaseResponse> getByNumber(
//            @PathVariable String number) {
//
//        return ResponseEntity.ok(
//                caseService.getCaseByNumber(number)
//        );
//    }
//
//    @GetMapping("/customer/{customerId}")
//    public ResponseEntity<List<CaseResponse>> getByCustomer(
//            @PathVariable UUID customerId) {
//
//        return ResponseEntity.ok(
//                caseService.getCasesByCustomer(customerId)
//        );
//    }
//
//    @PatchMapping("/{id}/status")
//    public ResponseEntity<CaseResponse> updateStatus(
//            @PathVariable UUID id,
//            @Valid @RequestBody CaseStatusRequest request,
//            @AuthenticationPrincipal Jwt jwt) {
//
//        UUID staffId = UUID.fromString(jwt.getSubject());
//
//        return ResponseEntity.ok(
//                caseService.updateStatus(
//                        id,
//                        request.status(),
//                        request.notes(),
//                        staffId
//                )
//        );
//    }
//
//    @PatchMapping("/{id}/assign")
//    public ResponseEntity<CaseResponse> assign(
//            @PathVariable UUID id, @Valid @RequestBody AssignCaseRequest request) {
//
//        return ResponseEntity.ok(
//                caseService.assignCase(id, request.staffId())
//        );
//    }
//
//    @PostMapping("/{id}/notes")
//    public ResponseEntity<Void> addNote(
//            @PathVariable UUID id,
//            @Valid @RequestBody CaseNoteRequest request,
//            @AuthenticationPrincipal Jwt jwt) {
//
//        UUID staffId = UUID.fromString(jwt.getSubject());
//
//        caseService.addNote(
//                id,
//                staffId,
//                request.note()
//        );
//
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .build();
//    }
//
//    @GetMapping("/{id}/history")
//    public ResponseEntity<List<CaseHistoryResponse>> getHistory(
//            @PathVariable UUID id) {
//
//        return ResponseEntity.ok(
//                caseService.getHistory(id)
//        );
//    }
}
