package za.co.capitec.Case_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.branch.Branch;
import za.co.capitec.Case_management.contract.IBranchService;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;
import za.co.capitec.Case_management.repository.BranchRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BranchService implements IBranchService {

    private final BranchRepository branchRepository;

    @Override
    public Branch createBranch(CreateBranchRequest request) {

        if (branchRepository.existsByBranchCode(request.getBranchCode())) {
            throw new RuntimeException("Branch code already exists");
        }

        Branch branch = new Branch();

        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setBranchCode(request.getBranchCode());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());
        branch.setActive(true);

        return branchRepository.save(branch);
    }

    @Override
    public Branch updateBranch(UUID id, UpdateBranchRequest request) {

        Branch branch = getBranchById(id);

        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());

        return branchRepository.save(branch);
    }

    @Override
    @Transactional(readOnly = true)
    public Branch getBranchById(UUID id) {

        return branchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getActiveBranches() {
        return branchRepository.findByIsActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getBranchesByCity(String city) {
        return branchRepository.findByCityIgnoreCase(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getBranchesByProvince(String province) {
        return branchRepository.findByProvinceIgnoreCase(province);
    }

    @Override
    public Branch deactivateBranch(UUID id) {

        Branch branch = getBranchById(id);

        branch.setActive(false);

        return branchRepository.save(branch);
    }

    @Override
    public Branch activateBranch(UUID id) {

        Branch branch = getBranchById(id);

        branch.setActive(true);

        return branchRepository.save(branch);
    }

    @Override
    public void deleteBranch(UUID id) {

        Branch branch = getBranchById(id);

        branchRepository.delete(branch);
    }
}