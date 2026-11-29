package za.co.capitec.Case_management.Contracts;

import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;

import java.util.List;
import java.util.UUID;

public interface IBranchService {
    Branch createBranch(CreateBranchRequest request);

    Branch updateBranch(UUID id, UpdateBranchRequest request);

    Branch getBranchById(UUID id);

    List<Branch> getAllBranches();

    List<Branch> getActiveBranches();

    List<Branch> getBranchesByCity(String city);

    List<Branch> getBranchesByProvince(String province);

    Branch deactivateBranch(UUID id);

    Branch activateBranch(UUID id);

    void deleteBranch(UUID id);
}
