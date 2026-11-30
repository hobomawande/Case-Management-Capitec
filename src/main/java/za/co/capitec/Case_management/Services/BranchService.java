package za.co.capitec.Case_management.Services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.Contracts.IBranchService;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;
import za.co.capitec.Case_management.Repository.IBranchRepository;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BranchService implements IBranchService {

    private final IBranchRepository branchRepository;

    @Override
    public Branch createBranch(CreateBranchRequest request) {
        log.info("*** checking requested branch is it does not exist already *** ");
        if (branchRepository.existsByBranchCode(request.getBranchCode())) {
            throw new RuntimeException("Branch code already exists");
        }
        log.info("** building branch record ****");
        Branch branch = new Branch();
        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setBranchCode(request.getBranchCode());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());
        branch.setActive(true);
        log.info("==== Completed operation : create user=== ");
        return branchRepository.save(branch);
    }

    @Override
    public Branch updateBranch(UUID id, UpdateBranchRequest request) {
        log.info("**** updating branch details**** ");
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found with ID: " + id));
        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());
        log.info("==== Completed operation : update branch === ");
        return branchRepository.save(branch);
    }

    @Override
    @Transactional(readOnly = true)
    public Branch getBranchById(UUID id) {
        log.info("*** retrieving branch infortion ****");
        Branch branch =  branchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found with ID: " + id));
        log.info("==== Completed operation : getBranchBbyId === ");
        return  branch;
    }

    @Override
    @Transactional(readOnly = true)
    public  List<Branch> getAllBranches() {
        log.info("*** retrieving all branches ****");
        List<Branch> branchList =  branchRepository.findAll();
        log.info("==== Completed operation : get all branches === ");
        return branchList;

    }

    @Override
    @Transactional(readOnly = true)
    public List<Branch> getActiveBranches() {
        log.info("*** retrieving active branches *****");
        List<Branch> branches = branchRepository.findByIsActive(true);
        log.info("==== Completed operation : getActiveBranches === ");
        return  branches;
    }

    @Override
    public Branch deactivateBranch(UUID id) {
        log.info("****  deactivate a branch  *****");
        Branch branch = getBranchById(id);
        branch.setActive(false);
        branch = branchRepository.save(branch);
        log.info("==== Completed operation : deactivateBranch === ");
        return branch;
    }

    @Override
    public Branch activateBranch(UUID id) {
        log.info("****  activate a branch  *****");
        Branch branch = getBranchById(id);
        branch.setActive(true);
        branch = branchRepository.save(branch);
        log.info("==== Completed operation : activateBranch === ");
        return branch;
    }

}