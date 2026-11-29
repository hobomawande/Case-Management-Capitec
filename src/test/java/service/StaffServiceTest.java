package service;

import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Services.StaffService;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private IStaffRepository staffRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private StaffService staffService;

    private UUID staffId;
    private StaffUser staff;

    @BeforeEach
    void setUp() {

        staffService = new StaffService(
                staffRepository,
                passwordEncoder
        );

        staffId = UUID.randomUUID();

        staff = new StaffUser();

        staff.setId(staffId);
        staff.setFullName("John Doe");
        staff.setEmail("john@test.com");
        staff.setRole(StaffRole.ADMIN);
        staff.setEnabled(true);
    }

    @Test
    void createStaff_ShouldCreateStaff_WhenEmailDoesNotExist() {

        RegisterStaffRequest request =
                mock(RegisterStaffRequest.class);

        when(request.email()).thenReturn(" JOHN@TEST.COM ");
        when(request.fullName()).thenReturn(" John Doe ");
        when(request.password()).thenReturn("Password123");
        when(request.role()).thenReturn(StaffRole.ADMIN);

        when(staffRepository.existsByEmailIgnoreCase("john@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encoded-password");

        when(staffRepository.save(any(StaffUser.class)))
                .thenAnswer(invocation -> {
                    StaffUser saved = invocation.getArgument(0);
                    saved.setId(staffId);
                    return saved;
                });

        StaffResponse response = staffService.createStaff(request);

        assertNotNull(response);
        assertEquals(staffId, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("john@test.com", response.email());
        assertEquals(StaffRole.ADMIN, response.role());
        assertTrue(response.enabled());

        verify(staffRepository)
                .existsByEmailIgnoreCase("john@test.com");

        verify(passwordEncoder)
                .encode("Password123");

        verify(staffRepository)
                .save(any(StaffUser.class));
    }

    @Test
    void createStaff_ShouldThrowException_WhenEmailAlreadyExists() {

        RegisterStaffRequest request =
                mock(RegisterStaffRequest.class);

        when(request.email()).thenReturn("john@test.com");

        when(staffRepository.existsByEmailIgnoreCase("john@test.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> staffService.createStaff(request)
        );

        assertEquals(
                "A Staff account with this email already exists",
                exception.getMessage()
        );

        verify(staffRepository, never())
                .save(any(StaffUser.class));

        verify(passwordEncoder, never())
                .encode(anyString());
    }

    @Test
    void createStaff_ShouldEncodePassword_BeforeSaving() {

        RegisterStaffRequest request =
                mock(RegisterStaffRequest.class);

        when(request.email()).thenReturn("john@test.com");
        when(request.fullName()).thenReturn("John Doe");
        when(request.password()).thenReturn("Password123");
        when(request.role()).thenReturn(StaffRole.STAFF);

        when(staffRepository.existsByEmailIgnoreCase(anyString()))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashed-password");

        when(staffRepository.save(any(StaffUser.class)))
                .thenAnswer(invocation -> {
                    StaffUser saved = invocation.getArgument(0);

                    assertEquals(
                            "hashed-password",
                            saved.getPasswordHash()
                    );

                    saved.setId(staffId);
                    return saved;
                });

        staffService.createStaff(request);

        verify(passwordEncoder).encode("Password123");
    }

    @Test
    void getAllStaff_ShouldReturnAllStaffMembers() {

        StaffUser secondStaff = new StaffUser();

        secondStaff.setId(UUID.randomUUID());
        secondStaff.setFullName("Jane Doe");
        secondStaff.setEmail("jane@test.com");
        secondStaff.setRole(StaffRole.STAFF);
        secondStaff.setEnabled(true);

        when(staffRepository.findAll())
                .thenReturn(List.of(staff, secondStaff));

        List<StaffResponse> response = staffService.getAllStaff();

        assertEquals(2, response.size());

        assertEquals("John Doe", response.get(0).fullName());
        assertEquals("Jane Doe", response.get(1).fullName());

        verify(staffRepository).findAll();
    }

    @Test
    void getStaffById_ShouldReturnStaff_WhenFound() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.of(staff));

        StaffResponse response =
                staffService.getStaffById(staffId);

        assertNotNull(response);
        assertEquals(staffId, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("john@test.com", response.email());
        assertEquals(StaffRole.ADMIN, response.role());

        verify(staffRepository).findById(staffId);
    }

    @Test
    void getStaffById_ShouldThrowException_WhenStaffDoesNotExist() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> staffService.getStaffById(staffId)
        );

        assertEquals(
                "Staff member not found",
                exception.getMessage()
        );
    }

    @Test
    void updateStaffRole_ShouldUpdateRole_WhenStaffExists() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.of(staff));

        when(staffRepository.save(staff))
                .thenReturn(staff);

        StaffResponse response =
                staffService.updateStaffRole(
                        staffId,
                        StaffRole.STAFF
                );

        assertEquals(StaffRole.STAFF, response.role());

        verify(staffRepository).save(staff);
    }

    @Test
    void updateStaffRole_ShouldThrowException_WhenStaffNotFound() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> staffService.updateStaffRole(
                        staffId,
                        StaffRole.STAFF
                )
        );

        verify(staffRepository, never())
                .save(any(StaffUser.class));
    }

    @Test
    void updateStaffStatus_ShouldDisableStaff_WhenEnabledIsFalse() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.of(staff));

        when(staffRepository.save(staff))
                .thenReturn(staff);

        StaffResponse response =
                staffService.updateStaffStatus(staffId, false);

        assertFalse(response.enabled());

        verify(staffRepository).save(staff);
    }

    @Test
    void updateStaffStatus_ShouldEnableStaff_WhenEnabledIsTrue() {

        staff.setEnabled(false);

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.of(staff));

        when(staffRepository.save(staff))
                .thenReturn(staff);

        StaffResponse response =
                staffService.updateStaffStatus(staffId, true);

        assertTrue(response.enabled());

        verify(staffRepository).save(staff);
    }

    @Test
    void updateStaffStatus_ShouldThrowException_WhenStaffNotFound() {

        when(staffRepository.findById(staffId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> staffService.updateStaffStatus(staffId, false)
        );

        verify(staffRepository, never())
                .save(any(StaffUser.class));
    }

    @Test
    void toResponse_ShouldMapStaffInformationCorrectly() {

        StaffResponse response = staffService.toResponse(staff);

        assertNotNull(response);

        assertEquals(staffId, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("john@test.com", response.email());
        assertEquals(StaffRole.ADMIN, response.role());
        assertTrue(response.enabled());
    }
}
