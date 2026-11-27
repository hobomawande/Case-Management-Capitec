package za.co.capitec.Case_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.branch.Branch;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BranchRepository
        extends JpaRepository<Branch, UUID> {

    Optional<Branch> findByBranchCode(String branchCode);

    boolean existsByBranchCode(String branchCode);

    List<Branch> findByIsActive(boolean isActive);

    List<Branch> findByCityIgnoreCase(String city);

    List<Branch> findByProvinceIgnoreCase(String province);
}