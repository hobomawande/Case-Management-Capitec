package za.co.capitec.Case_management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.Branch.Branch;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IBranchRepository
        extends JpaRepository<Branch, UUID> {

    Optional<Branch> findByBranchCode(String branchCode);

    boolean existsByBranchCode(String branchCode);

    List<Branch> findByIsActive(boolean isActive);

    List<Branch> findByCityIgnoreCase(String city);

    List<Branch> findByProvinceIgnoreCase(String province);
}