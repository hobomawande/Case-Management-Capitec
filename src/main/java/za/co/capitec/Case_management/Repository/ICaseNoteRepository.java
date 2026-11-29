package za.co.capitec.Case_management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.cases.CaseNote;

import java.util.List;
import java.util.UUID;

public interface ICaseNoteRepository
        extends JpaRepository<CaseNote, UUID> {

    List<CaseNote>
    findByCaseRecordIdOrderByCreatedAtDesc(
            UUID caseId
    );
}