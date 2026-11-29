package service;

import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Services.AuthService;
import za.co.capitec.Case_management.Services.JwtService;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private IStaffRepository staffRepository;

    @Mock
    private JwtService jwtService;


    private AuthService authService;

    private LoginRequest loginRequest;
    private StaffUser staff;
    private UUID staffId;

    private final long expiration = 900;

    @BeforeEach
    void setUp() {

        staffId = UUID.randomUUID();

        loginRequest = new LoginRequest();
        loginRequest.setEmail("admin@test.com");
        loginRequest.setPassword("Password123");

        staff = mock(StaffUser.class);

        when(staff.getId()).thenReturn(staffId);
        when(staff.getFullName()).thenReturn("John Doe");
        when(staff.getEmail()).thenReturn("admin@test.com");
        when(staff.getRole()).thenReturn(StaffRole.ADMIN);

        authService = new AuthService(
                authenticationManager,
                staffRepository,
                jwtService,
                expiration
        );
    }

    @Test
    void login_ShouldReturnAuthResponse_WhenCredentialsAreValid() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("mock-jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);

        assertEquals("mock-jwt-token", response.accessToken());

        assertEquals("Bearer", response.tokenType());

        assertEquals(staffId, response.staffId());

        assertEquals("John Doe", response.fullName());

        assertEquals("admin@test.com", response.email());

        assertNotNull(response.expiresAt());

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(staffRepository, times(1))
                .findByEmail("admin@test.com");

        verify(jwtService, times(1))
                .generateToken(staff);
    }

    @Test
    void login_ShouldTrimEmail_BeforeAuthentication() {

        loginRequest.setEmail("  admin@test.com  ");

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("mock-jwt-token");

        authService.login(loginRequest);

        verify(authenticationManager).authenticate(
                argThat(authentication ->
                        authentication.getPrincipal()
                                .equals("admin@test.com")
                )
        );

        verify(staffRepository)
                .findByEmail("admin@test.com");
    }

    @Test
    void login_ShouldGenerateJwtToken_WhenAuthenticationSucceeds() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("test-token-123");

        AuthResponse response = authService.login(loginRequest);

        assertEquals("test-token-123", response.accessToken());

        verify(jwtService, times(1))
                .generateToken(staff);
    }


    @Test
    void login_ShouldReturnBearerTokenType() {

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("test-token");

        AuthResponse response = authService.login(loginRequest);

        assertEquals("Bearer", response.tokenType());
    }


    @Test
    void login_ShouldReturnCorrectTokenExpiration() {

        Instant beforeLogin = Instant.now();

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("test-token");

        AuthResponse response = authService.login(loginRequest);

        Instant afterLogin = Instant.now();

        assertFalse(response.expiresAt().isBefore(
                beforeLogin.plusSeconds(expiration)));

        assertFalse(response.expiresAt().isAfter(
                afterLogin.plusSeconds(expiration)));
    }

    @Test
    void login_ShouldReturnCorrectStaffInformation() {

        when(staff.getRole())
                .thenReturn(za.co.capitec.Case_management.Staff.StaffRole.ADMIN);

        when(staffRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(staff));

        when(jwtService.generateToken(staff))
                .thenReturn("test-token");

        AuthResponse response = authService.login(loginRequest);

        assertEquals(staffId, response.staffId());

        assertEquals("John Doe", response.fullName());

        assertEquals("admin@test.com", response.email());

        assertEquals("ADMIN", response.role());
    }
}
