package za.co.capitec.Case_management.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.Contracts.IBranchService;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;
import za.co.capitec.Case_management.Repository.IBranchRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BranchService implements IBranchService {

    private final IBranchRepository iBranchRepository;

    @Override
    public Branch createBranch(CreateBranchRequest request) {

        if (iBranchRepository.existsByBranchCode(request.getBranchCode())) {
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
        return iBranchRepository.save(branch);
    }

    @Override
    public Branch updateBranch(UUID id, UpdateBranchRequest request) {

        Branch branch = getBranchById(id);
        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());

        return iBranchRepository.save(branch);
    }

    @Override
    @Transactional(readOnly = true)
    public Branch getBranchById(UUID id) {

        return iBranchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getAllBranches() {
        return iBranchRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getActiveBranches() {
        return iBranchRepository.findByIsActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getBranchesByCity(String city) {
        return iBranchRepository.findByCityIgnoreCase(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getBranchesByProvince(String province) {
        return iBranchRepository.findByProvinceIgnoreCase(province);
    }

    @Override
    public Branch deactivateBranch(UUID id) {

        Branch branch = getBranchById(id);

        branch.setActive(false);

        return iBranchRepository.save(branch);
    }

    @Override
    public Branch activateBranch(UUID id) {

        Branch branch = getBranchById(id);

        branch.setActive(true);

        return iBranchRepository.save(branch);
    }

    @Override
    public void deleteBranch(UUID id) {

        Branch branch = getBranchById(id);

        iBranchRepository.delete(branch);
    }
}