package za.co.capitec.Case_management.Repository;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface ICaseRepository
        extends JpaRepository<CaseRecord, UUID> {

    Optional<CaseRecord> findByCaseNumber(
            String caseNumber
    );

    List<CaseRecord> findByCustomerId(UUID customerId);

    List<CaseRecord> findByStatus(CaseStatus status);

    List<CaseRecord> findByAssignedToId(UUID staffId);
    Optional<CaseRecord> findByAppointmentId(UUID appointmentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CaseRecord c WHERE c.id = :id")
    Optional<CaseRecord> findByIdForUpdate(
            @Param("id") UUID id
    );
}