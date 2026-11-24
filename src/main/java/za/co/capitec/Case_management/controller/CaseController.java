package za.co.capitec.Case_management.controller;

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
    public CaseRecord updateStatus(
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
