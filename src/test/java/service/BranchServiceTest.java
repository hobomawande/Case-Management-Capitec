package service;

import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.Repository.IBranchRepository;
import za.co.capitec.Case_management.Services.BranchService;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {

    @Mock
    private IBranchRepository branchRepository;

    private BranchService branchService;

    private UUID branchId;
    private Branch branch;

    private CreateBranchRequest createRequest;
    private UpdateBranchRequest updateRequest;

    @BeforeEach
    void setUp() {

        branchService = new BranchService(branchRepository);

        branchId = UUID.randomUUID();

        branch = new Branch();

        createRequest = mock(CreateBranchRequest.class);
        updateRequest = mock(UpdateBranchRequest.class);
    }

    @Test
    void createBranch_ShouldCreateBranch_WhenCodeDoesNotExist() {

        when(branchRepository.existsByBranchCode("JHB001"))
                .thenReturn(false);

        when(createRequest.getBranchName())
                .thenReturn("Johannesburg Branch");

        when(createRequest.getAddress())
                .thenReturn("123 Main Street");

        when(createRequest.getBranchCode())
                .thenReturn("JHB001");

        when(createRequest.getCity())
                .thenReturn("Johannesburg");

        when(createRequest.getProvince())
                .thenReturn("Gauteng");

        when(createRequest.getPostalCode())
                .thenReturn("2000");

        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Branch response = branchService.createBranch(createRequest);

        assertNotNull(response);

        assertEquals("Johannesburg Branch", response.getBranchName());
        assertEquals("123 Main Street", response.getAddress());
        assertEquals("JHB001", response.getBranchCode());
        assertEquals("Johannesburg", response.getCity());
        assertEquals("Gauteng", response.getProvince());
        assertEquals("2000", response.getPostalCode());
        assertTrue(response.isActive());

        verify(branchRepository).existsByBranchCode("JHB001");
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void createBranch_ShouldThrowException_WhenBranchCodeExists() {

        when(createRequest.getBranchCode())
                .thenReturn("JHB001");

        when(branchRepository.existsByBranchCode("JHB001"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> branchService.createBranch(createRequest)
        );

        assertEquals(
                "Branch code already exists",
                exception.getMessage()
        );

        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    void updateBranch_ShouldUpdateBranch_WhenBranchExists() {

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.of(branch));

        when(updateRequest.getBranchName())
                .thenReturn("Updated Branch");

        when(updateRequest.getAddress())
                .thenReturn("Updated Address");

        when(updateRequest.getCity())
                .thenReturn("Pretoria");

        when(updateRequest.getProvince())
                .thenReturn("Gauteng");

        when(updateRequest.getPostalCode())
                .thenReturn("0002");

        when(branchRepository.save(branch))
                .thenReturn(branch);

        Branch response = branchService.updateBranch(
                branchId,
                updateRequest
        );

        assertNotNull(response);

        assertEquals("Updated Branch", response.getBranchName());
        assertEquals("Updated Address", response.getAddress());
        assertEquals("Pretoria", response.getCity());
        assertEquals("Gauteng", response.getProvince());
        assertEquals("0002", response.getPostalCode());

        verify(branchRepository).save(branch);
    }


    @Test
    void getBranchById_ShouldReturnBranch_WhenFound() {

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.of(branch));

        Branch response = branchService.getBranchById(branchId);

        assertNotNull(response);
        assertSame(branch, response);

        verify(branchRepository).findById(branchId);
    }

    @Test
    void getBranchById_ShouldThrowException_WhenNotFound() {

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> branchService.getBranchById(branchId)
        );

        assertEquals(
                "Branch not found with ID: " + branchId,
                exception.getMessage()
        );
    }

    @Test
    void getAllBranches_ShouldReturnAllBranches() {

        List<Branch> branches = List.of(
                new Branch(),
                new Branch(),
                new Branch()
        );

        when(branchRepository.findAll())
                .thenReturn(branches);

        List<Branch> response = branchService.getAllBranches();

        assertEquals(3, response.size());
        assertEquals(branches, response);

        verify(branchRepository).findAll();
    }

    @Test
    void getActiveBranches_ShouldReturnActiveBranches() {

        List<Branch> branches = List.of(
                new Branch(),
                new Branch()
        );

        when(branchRepository.findByIsActive(true))
                .thenReturn(branches);

        List<Branch> response = branchService.getActiveBranches();

        assertEquals(2, response.size());

        verify(branchRepository).findByIsActive(true);
    }

    @Test
    void getBranchesByCity_ShouldReturnBranches() {

        String city = "Johannesburg";

        List<Branch> branches = List.of(new Branch());

        when(branchRepository.findByCityIgnoreCase(city))
                .thenReturn(branches);

        List<Branch> response =
                branchService.getBranchesByCity(city);

        assertEquals(1, response.size());

        verify(branchRepository).findByCityIgnoreCase(city);
    }


    @Test
    void getBranchesByProvince_ShouldReturnBranches() {

        String province = "Gauteng";

        List<Branch> branches = List.of(
                new Branch(),
                new Branch()
        );

        when(branchRepository.findByProvinceIgnoreCase(province))
                .thenReturn(branches);

        List<Branch> response =
                branchService.getBranchesByProvince(province);

        assertEquals(2, response.size());

        verify(branchRepository)
                .findByProvinceIgnoreCase(province);
    }

    @Test
    void deactivateBranch_ShouldSetActiveFalse() {

        branch.setActive(true);

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.of(branch));

        when(branchRepository.save(branch))
                .thenReturn(branch);

        Branch response =
                branchService.deactivateBranch(branchId);

        assertFalse(response.isActive());

        verify(branchRepository).save(branch);
    }


    @Test
    void activateBranch_ShouldSetActiveTrue() {

        branch.setActive(false);

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.of(branch));

        when(branchRepository.save(branch))
                .thenReturn(branch);

        Branch response =
                branchService.activateBranch(branchId);

        assertTrue(response.isActive());

        verify(branchRepository).save(branch);
    }

    @Test
    void deleteBranch_ShouldDeleteBranch_WhenFound() {

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.of(branch));

        branchService.deleteBranch(branchId);

        verify(branchRepository).findById(branchId);

        verify(branchRepository).delete(branch);
    }

    @Test
    void deleteBranch_ShouldThrowException_WhenNotFound() {

        when(branchRepository.findById(branchId))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> branchService.deleteBranch(branchId)
        );

        verify(branchRepository, never()).delete(any(Branch.class));
    }
}
