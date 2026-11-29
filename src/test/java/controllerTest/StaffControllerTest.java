package controllerTest;

import za.co.capitec.Case_management.Controller.StaffController;
import za.co.capitec.Case_management.Services.StaffService;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;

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
class StaffControllerTest {

    @Mock
    private StaffService staffService;

    @InjectMocks
    private StaffController staffController;

    private UUID staffId;
    private StaffResponse staffResponse;
    private RegisterStaffRequest registerRequest;

    @BeforeEach
    void setUp() {

        staffId = UUID.randomUUID();

        // Mock response and request
        staffResponse = mock(StaffResponse.class);

        registerRequest = mock(RegisterStaffRequest.class);
    }

    @Test
    void createStaff_ShouldReturn201_WhenSuccessful() {

        when(staffService.createStaff(registerRequest))
                .thenReturn(staffResponse);

        ResponseEntity<StaffResponse> response =
                staffController.createStaff(registerRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertNotNull(response.getBody());

        assertSame(staffResponse, response.getBody());

        verify(staffService, times(1))
                .createStaff(registerRequest);
    }

    @Test
    void getAllStaff_ShouldReturnAllStaff() {

        List<StaffResponse> staffList = List.of(
                mock(StaffResponse.class),
                mock(StaffResponse.class),
                mock(StaffResponse.class)
        );

        when(staffService.getAllStaff())
                .thenReturn(staffList);

        ResponseEntity<List<StaffResponse>> response =
                staffController.getAllStaff();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(3, response.getBody().size());

        assertEquals(staffList, response.getBody());

        verify(staffService, times(1))
                .getAllStaff();
    }

    @Test
    void getStaffById_ShouldReturnStaff_WhenFound() {

        when(staffService.getStaffById(staffId))
                .thenReturn(staffResponse);

        ResponseEntity<StaffResponse> response =
                staffController.getStaffById(staffId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(staffResponse, response.getBody());

        verify(staffService, times(1))
                .getStaffById(staffId);
    }

    // =========================================
    // TEST 4: UPDATE STAFF ROLE
    // =========================================

    @Test
    void updateRole_ShouldReturnUpdatedStaff() {

        StaffRole role = StaffRole.ADMIN;

        when(staffService.updateStaffRole(staffId, role))
                .thenReturn(staffResponse);

        ResponseEntity<StaffResponse> response =
                staffController.updateRole(staffId, role);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(staffResponse, response.getBody());

        verify(staffService, times(1))
                .updateStaffRole(staffId, role);
    }

    @Test
    void updateStatus_ShouldReturnUpdatedStaff_WhenEnabled() {

        boolean enabled = true;

        when(staffService.updateStaffStatus(staffId, enabled))
                .thenReturn(staffResponse);

        ResponseEntity<StaffResponse> response =
                staffController.updateStatus(staffId, enabled);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(staffResponse, response.getBody());

        verify(staffService, times(1))
                .updateStaffStatus(staffId, enabled);
    }

    @Test
    void updateStatus_ShouldDisableStaff_WhenEnabledIsFalse() {

        boolean enabled = false;

        when(staffService.updateStaffStatus(staffId, enabled))
                .thenReturn(staffResponse);

        ResponseEntity<StaffResponse> response =
                staffController.updateStatus(staffId, enabled);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertSame(staffResponse, response.getBody());

        verify(staffService, times(1))
                .updateStaffStatus(staffId, false);
    }

    @Test
    void getStaffById_ShouldCallServiceOnlyOnce() {

        when(staffService.getStaffById(staffId))
                .thenReturn(staffResponse);

        staffController.getStaffById(staffId);

        verify(staffService, only())
                .getStaffById(staffId);
    }
}

