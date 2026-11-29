package za.co.capitec.Case_management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.cases.CaseHistory;

import java.util.List;
import java.util.UUID;

public interface ICaseHistoryRepository
        extends JpaRepository<CaseHistory, UUID> {

    List<CaseHistory>
    findByCaseRecordIdOrderByCreatedAtDesc(
            UUID caseId
    );
}