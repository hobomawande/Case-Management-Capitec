package za.co.capitec.Case_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.cases.CaseHistory;
import za.co.capitec.Case_management.cases.CaseNote;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;
import za.co.capitec.Case_management.dto.request.CreateCaseRequest;
import za.co.capitec.Case_management.dto.response.CaseHistoryResponse;
import za.co.capitec.Case_management.dto.response.CaseResponse;
import za.co.capitec.Case_management.repository.*;
import za.co.capitec.Case_management.staff.StaffRole;
import za.co.capitec.Case_management.staff.StaffUser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class CaseManagementService {

    private final CaseRepository caseRepository;
    private final StaffRepository customerRepository;
    private final CaseHistoryRepository historyRepository;
    private final CaseNoteRepository noteRepository;

    @Transactional
    public CaseResponse createCase(CreateCaseRequest request) {

        StaffUser customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord record = new CaseRecord();

        record.setCaseNumber(
                "CASE-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        record.setCustomer(customer);
        record.setDescription(request.description());
        record.setPriority(request.priority());
        record.setStatus(CaseStatus.OPEN);

        if (request.assignedToId() != null) {
            record.setAssignedTo(
                    getAssignableStaff(request.assignedToId())
            );
        }

        record = caseRepository.save(record);

        saveHistory(
                record,
                null,
                CaseStatus.OPEN,
                "Case created",
                null
        );

        return mapToResponse(record);
    }

    @Transactional(readOnly = true)
    public List<CaseResponse> getAllCases() {

        return caseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CaseResponse getCase(UUID id) {

        return caseRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Case not found"));
    }

    @Transactional(readOnly = true)
    public CaseResponse getCaseByNumber(String number) {

        return caseRepository.findByCaseNumber(number)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Case not found"));
    }

    @Transactional(readOnly = true)
    public List<CaseResponse> getCasesByCustomer(
            UUID customerId) {

        return caseRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public CaseResponse updateStatus(
            UUID caseId,
            CaseStatus newStatus,
            String notes,
            UUID staffId) {

        CaseRecord record = caseRepository
                .findByIdForUpdate(caseId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Case not found"));

        StaffUser staff = getAssignableStaff(staffId);

        CaseStatus oldStatus = record.getStatus();

        if (!isValidTransition(oldStatus, newStatus)) {
            throw new IllegalStateException(
                    "Invalid transition from "
                            + oldStatus + " to " + newStatus);
        }

        if (newStatus == CaseStatus.RESOLVED
                && (notes == null || notes.isBlank())) {
            throw new IllegalArgumentException(
                    "Resolution details are required");
        }

        record.setStatus(newStatus);

        if (newStatus == CaseStatus.RESOLVED) {
            record.setResolution(notes);
        }

        if (newStatus == CaseStatus.CLOSED) {
            record.setClosedAt(LocalDateTime.now());
        }

        if (newStatus == CaseStatus.IN_PROGRESS &&
                oldStatus == CaseStatus.RESOLVED) {
            record.setResolution(null);
            record.setClosedAt(null);
        }

        caseRepository.save(record);

        saveHistory(
                record,
                oldStatus,
                newStatus,
                notes,
                staff
        );

        return mapToResponse(record);
    }

    @Transactional
    public CaseResponse assignCase(
            UUID caseId, UUID staffId) {

        CaseRecord record = caseRepository
                .findByIdForUpdate(caseId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Case not found"));

        StaffUser staff = getAssignableStaff(staffId);

        if (record.getStatus() == CaseStatus.CLOSED ||
                record.getStatus() == CaseStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot assign a closed or cancelled case");
        }

        record.setAssignedTo(staff);

        caseRepository.save(record);

        return mapToResponse(record);
    }

    @Transactional
    public void addNote(
            UUID caseId, UUID staffId, String noteText) {

        CaseRecord record = caseRepository
                .findByIdForUpdate(caseId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Case not found"));

        if (record.getStatus() == CaseStatus.CLOSED ||
                record.getStatus() == CaseStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot add notes to a closed case");
        }

        StaffUser staff = getAssignableStaff(staffId);

        CaseNote note = new CaseNote();
        note.setCaseRecord(record);
        note.setStaff(staff);
        note.setNote(noteText);

        noteRepository.save(note);
    }

    @Transactional(readOnly = true)
    public List<CaseHistoryResponse> getHistory(UUID caseId) {

        if (!caseRepository.existsById(caseId)) {
            throw new IllegalArgumentException(
                    "Case not found");
        }

        return historyRepository
                .findByCaseRecordIdOrderByCreatedAtDesc(caseId)
                .stream()
                .map(h -> new CaseHistoryResponse(
                        h.getId(),
                        h.getOldStatus(),
                        h.getNewStatus(),
                        h.getNotes(),
                        h.getUpdatedBy() != null
                                ? h.getUpdatedBy().getId() : null,
                        h.getUpdatedBy() != null
                                ? h.getUpdatedBy().getFullName() : null,
                        h.getCreatedAt()
                ))
                .toList();
    }

    private StaffUser getAssignableStaff(UUID staffId) {

        StaffUser staff = customerRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"));

        if (!staff.isEnabled() ||
                staff.getRole() == StaffRole.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Staff member cannot manage cases");
        }

        return staff;
    }

    private void saveHistory(
            CaseRecord record,
            CaseStatus oldStatus,
            CaseStatus newStatus,
            String notes,
            StaffUser staff) {

        CaseHistory history = new CaseHistory();

        history.setCaseRecord(record);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNotes(notes);
        history.setUpdatedBy(staff);

        historyRepository.save(history);
    }

    private boolean isValidTransition( CaseStatus oldStatus, CaseStatus newStatus) {

        return switch (oldStatus) {
            case OPEN ->
                    newStatus == CaseStatus.IN_PROGRESS ||
                            newStatus == CaseStatus.CANCELLED || newStatus == CaseStatus.RESCHEDULE;

            case IN_PROGRESS ->
                    newStatus == CaseStatus.PENDING ||
                            newStatus == CaseStatus.RESOLVED ||
                            newStatus == CaseStatus.CANCELLED || newStatus == CaseStatus.RESCHEDULE;

            case PENDING ->
                    newStatus == CaseStatus.IN_PROGRESS ||
                            newStatus == CaseStatus.CANCELLED || newStatus == CaseStatus.RESCHEDULE;

            case RESOLVED ->
                    newStatus == CaseStatus.CLOSED ||
                            newStatus == CaseStatus.IN_PROGRESS || newStatus == CaseStatus.RESCHEDULE;
            case RESCHEDULE -> newStatus == CaseStatus.IN_PROGRESS ||newStatus ==  CaseStatus.CANCELLED
                    || newStatus == CaseStatus.CLOSED || newStatus == CaseStatus.DELETED;

            case CLOSED, CANCELLED, DELETED , COMPLETED, NO_SHOW  -> false;
        };
    }

    private CaseResponse mapToResponse(CaseRecord c) {

        return new CaseResponse(
                c.getId(),
                c.getCaseNumber(),
                c.getCustomer().getId(),
                c.getCustomer().getFullName(),
                c.getAppointment() != null
                        ? c.getAppointment().getId() : null,
                c.getAssignedTo() != null
                        ? c.getAssignedTo().getId() : null,
                c.getAssignedTo() != null
                        ? c.getAssignedTo().getFullName() : null,
                c.getPriority(),
                c.getStatus(),
                c.getDescription(),
                c.getResolution(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                c.getClosedAt()
        );
    }
}
