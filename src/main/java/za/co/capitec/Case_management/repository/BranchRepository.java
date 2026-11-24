package za.co.capitec.Case_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.branch.Branch;

import java.util.List;
import java.util.UUID;

public interface BranchRepository
        extends JpaRepository<Branch, UUID> {

    List<Branch> findByIsActiveTrue();

    boolean existsByBranchName(String branchName);
}