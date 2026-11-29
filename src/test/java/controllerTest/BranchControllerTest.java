package controllerTest;

import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.Controller.BranchController;
import za.co.capitec.Case_management.Services.BranchService;
import za.co.capitec.Case_management.dto.request.CreateBranchRequest;
import za.co.capitec.Case_management.dto.request.UpdateBranchRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchControllerTest {

    @Mock
    private BranchService branchService;

    @InjectMocks
    private BranchController branchController;

    private UUID branchId;
    private Branch branch;
    private CreateBranchRequest createRequest;
    private UpdateBranchRequest updateRequest;

    @BeforeEach
    void setUp() {

        branchId = UUID.randomUUID();

        branch = mock(Branch.class);

        createRequest = mock(CreateBranchRequest.class);

        updateRequest = mock(UpdateBranchRequest.class);
    }

    @Test
    void createBranch_ShouldReturn201_WhenSuccessful() {

        when(branchService.createBranch(createRequest))
                .thenReturn(branch);

        ResponseEntity<Branch> response =
                branchController.createBranch(createRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertNotNull(response.getBody());

        assertSame(branch, response.getBody());

        verify(branchService, times(1))
                .createBranch(createRequest);
    }

    @Test
    void updateBranch_ShouldReturn200_WhenSuccessful() {

        when(branchService.updateBranch(branchId, updateRequest))
                .thenReturn(branch);

        ResponseEntity<Branch> response =
                branchController.updateBranch(branchId, updateRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(branch, response.getBody());

        verify(branchService, times(1))
                .updateBranch(branchId, updateRequest);
    }

    @Test
    void getAllBranches_ShouldReturnAllBranches() {

        List<Branch> branches = List.of(
                mock(Branch.class),
                mock(Branch.class),
                mock(Branch.class)
        );

        when(branchService.getAllBranches())
                .thenReturn(branches);

        ResponseEntity<List<Branch>> response =
                branchController.getAllBranches();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(3, response.getBody().size());

        assertEquals(branches, response.getBody());

        verify(branchService, times(1))
                .getAllBranches();
    }

    @Test
    void getBranchById_ShouldReturnBranch_WhenFound() {

        when(branchService.getBranchById(branchId))
                .thenReturn(branch);

        ResponseEntity<Branch> response =
                branchController.getBranchById(branchId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(branch, response.getBody());

        verify(branchService, times(1))
                .getBranchById(branchId);
    }

    @Test
    void getActiveBranches_ShouldReturnActiveBranches() {

        List<Branch> branches = List.of(
                mock(Branch.class),
                mock(Branch.class)
        );

        when(branchService.getActiveBranches())
                .thenReturn(branches);

        ResponseEntity<List<Branch>> response =
                branchController.getActiveBranches();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(2, response.getBody().size());

        assertEquals(branches, response.getBody());

        verify(branchService, times(1))
                .getActiveBranches();
    }

    @Test
    void getBranchesByCity_ShouldReturnBranches() {

        String city = "Johannesburg";

        List<Branch> branches = List.of(
                mock(Branch.class),
                mock(Branch.class)
        );

        when(branchService.getBranchesByCity(city))
                .thenReturn(branches);

        ResponseEntity<List<Branch>> response =
                branchController.getBranchesByCity(city);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(2, response.getBody().size());

        verify(branchService, times(1))
                .getBranchesByCity(city);
    }

    @Test
    void getBranchesByProvince_ShouldReturnBranches() {

        String province = "Gauteng";

        List<Branch> branches = List.of(
                mock(Branch.class),
                mock(Branch.class)
        );

        when(branchService.getBranchesByProvince(province))
                .thenReturn(branches);

        ResponseEntity<List<Branch>> response =
                branchController.getBranchesByProvince(province);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(2, response.getBody().size());

        verify(branchService, times(1))
                .getBranchesByProvince(province);
    }

    @Test
    void deactivateBranch_ShouldReturnUpdatedBranch() {

        when(branchService.deactivateBranch(branchId))
                .thenReturn(branch);

        ResponseEntity<Branch> response =
                branchController.deactivateBranch(branchId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(branch, response.getBody());

        verify(branchService, times(1))
                .deactivateBranch(branchId);
    }

    @Test
    void activateBranch_ShouldReturnUpdatedBranch() {

        when(branchService.activateBranch(branchId))
                .thenReturn(branch);

        ResponseEntity<Branch> response =
                branchController.activateBranch(branchId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(branch, response.getBody());

        verify(branchService, times(1))
                .activateBranch(branchId);
    }

    @Test
    void deleteBranch_ShouldReturn204_WhenSuccessful() {

        doNothing().when(branchService)
                .deleteBranch(branchId);

        ResponseEntity<Void> response =
                branchController.deleteBranch(branchId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        assertNull(response.getBody());

        verify(branchService, times(1))
                .deleteBranch(branchId);
    }

    @Test
    void controller_ShouldNotCallUnexpectedMethods() {

        when(branchService.getBranchById(branchId))
                .thenReturn(branch);

        branchController.getBranchById(branchId);

        verify(branchService, only())
                .getBranchById(branchId);
    }
}
