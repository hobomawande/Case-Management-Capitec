package za.co.capitec.Case_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.cases.CaseHistory;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;
import za.co.capitec.Case_management.repository.CaseHistoryRepository;
import za.co.capitec.Case_management.repository.CaseRepository;
import za.co.capitec.Case_management.repository.StaffRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CaseManagementService {

    private final CaseRepository caseRepository;
    private final CaseHistoryRepository historyRepository;
    private final StaffRepository staffRepository;

    @Transactional
    public CaseRecord updateStatus(
            UUID caseId,
            CaseStatus newStatus,
            String notes,
            UUID staffId) {

        CaseRecord record = caseRepository
                .findByIdForUpdate(caseId)
                .orElseThrow(() ->
                        new RuntimeException("Case not found"));

        CaseStatus oldStatus = record.getStatus();

        if (!isValidTransition(oldStatus, newStatus)) {
            throw new IllegalStateException(
                    "Invalid case status transition");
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

        record.setUpdatedAt(LocalDateTime.now());

        CaseHistory history = new CaseHistory();
        history.setCaseRecord(record);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNotes(notes);
        history.setUpdatedBy(
                staffRepository.findById(staffId)
                        .orElseThrow(() ->
                                new RuntimeException("Staff not found"))
        );

        historyRepository.save(history);

        return caseRepository.save(record);
    }

    private boolean isValidTransition(
            CaseStatus oldStatus,
            CaseStatus newStatus) {

        return switch (oldStatus) {
            case OPEN ->
                    newStatus == CaseStatus.IN_PROGRESS
                            || newStatus == CaseStatus.CANCELLED;

            case IN_PROGRESS ->
                    newStatus == CaseStatus.PENDING
                            || newStatus == CaseStatus.RESOLVED
                            || newStatus == CaseStatus.CANCELLED;

            case PENDING ->
                    newStatus == CaseStatus.IN_PROGRESS
                            || newStatus == CaseStatus.CANCELLED;

            case RESOLVED ->
                    newStatus == CaseStatus.CLOSED
                            || newStatus == CaseStatus.IN_PROGRESS;

            case CLOSED, CANCELLED -> false;
        };
    }
}
