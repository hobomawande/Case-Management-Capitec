package service;

import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Services.CustomUserDetailsService;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.Staff.StaffRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private IStaffRepository staffRepository;

    private CustomUserDetailsService userDetailsService;

    private StaffUser staff;

    @BeforeEach
    void setUp() {

        userDetailsService =
                new CustomUserDetailsService(staffRepository);

        staff = mock(StaffUser.class);

        lenient().when(staff.getEmail())
                .thenReturn("admin@test.com");

        lenient().when(staff.getPasswordHash())
                .thenReturn("encoded-password");

        lenient().when(staff.getRole())
                .thenReturn(StaffRole.ADMIN);

        lenient().when(staff.isEnabled())
                .thenReturn(true);
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenStaffExists() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        UserDetails response =
                userDetailsService.loadUserByUsername("admin@test.com");

        assertNotNull(response);

        assertEquals("admin@test.com", response.getUsername());

        assertEquals("encoded-password", response.getPassword());

        assertTrue(response.isEnabled());

        assertTrue(response.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                ));

        verify(staffRepository)
                .findByEmail("admin@test.com");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenStaffDoesNotExist() {

        when(staffRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        UsernameNotFoundException exception =
                assertThrows(
                        UsernameNotFoundException.class,
                        () -> userDetailsService.loadUserByUsername(
                                "unknown@test.com"
                        )
                );

        assertEquals(
                "Staff account not found",
                exception.getMessage()
        );

        verify(staffRepository)
                .findByEmail("unknown@test.com");
    }

    @Test
    void loadUserByUsername_ShouldReturnDisabledUser_WhenAccountIsDisabled() {

        when(staff.isEnabled()).thenReturn(false);

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        UserDetails response =
                userDetailsService.loadUserByUsername("admin@test.com");

        assertNotNull(response);

        assertFalse(response.isEnabled());

        verify(staffRepository)
                .findByEmail("admin@test.com");
    }

    @Test
    void loadUserByUsername_ShouldAssignCorrectRole() {

        when(staff.getRole()).thenReturn(StaffRole.STAFF);

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        UserDetails response =
                userDetailsService.loadUserByUsername("admin@test.com");

        assertTrue(response.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_STAFF")
                ));
    }

    @Test
    void loadUserByUsername_ShouldReturnStoredPasswordHash() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        UserDetails response =
                userDetailsService.loadUserByUsername("admin@test.com");

        assertEquals("encoded-password", response.getPassword());
    }

    @Test
    void loadUserByUsername_ShouldReturnStaffEmailAsUsername() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        UserDetails response =
                userDetailsService.loadUserByUsername("admin@test.com");

        assertEquals("admin@test.com", response.getUsername());
    }
}
