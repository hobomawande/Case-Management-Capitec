package za.co.capitec.Case_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.cases.CaseHistory;

import java.util.List;
import java.util.UUID;

public interface CaseHistoryRepository
        extends JpaRepository<CaseHistory, UUID> {

    List<CaseHistory>
    findByCaseRecordIdOrderByCreatedAtDesc(
            UUID caseId
    );
}