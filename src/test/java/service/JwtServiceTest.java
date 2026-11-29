package service;
import za.co.capitec.Case_management.Services.JwtService;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.Staff.StaffRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private StaffUser staff;

    private JwtService jwtService;

    private final long expiration = 900;

    private UUID staffId;

    @BeforeEach
    void setUp() {

        staffId = UUID.randomUUID();

        jwtService = new JwtService(
                jwtEncoder,
                expiration
        );

        lenient().when(staff.getId()).thenReturn(staffId);

        lenient().when(staff.getEmail())
                .thenReturn("admin@test.com");

        lenient().when(staff.getFullName())
                .thenReturn("John Doe");

        lenient().when(staff.getRole())
                .thenReturn(StaffRole.ADMIN);
    }

    @Test
    void generateToken_ShouldReturnJwtToken() {

        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue())
                .thenReturn("mock-jwt-token");

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        String token = jwtService.generateToken(staff);

        assertNotNull(token);

        assertEquals("mock-jwt-token", token);

        verify(jwtEncoder, times(1))
                .encode(any(JwtEncoderParameters.class));
    }

    @Test
    void generateToken_ShouldUseStaffEmailAsSubject() {

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        JwtEncoderParameters parameters =
                captureJwtParameters();

        assertEquals(
                "admin@test.com",
                parameters.getClaims().getSubject()
        );
    }

    @Test
    void generateToken_ShouldIncludeStaffId() {

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        JwtEncoderParameters parameters =
                captureJwtParameters();

        assertEquals(
                staffId.toString(),
                parameters.getClaims().getClaim("staffId")
        );
    }

    @Test
    void generateToken_ShouldIncludeFullName() {

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        JwtEncoderParameters parameters =
                captureJwtParameters();

        assertEquals(
                "John Doe",
                parameters.getClaims().getClaim("fullName")
        );
    }

    @Test
    void generateToken_ShouldIncludeStaffRole() {

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        JwtEncoderParameters parameters =
                captureJwtParameters();

        assertEquals(
                java.util.List.of("ROLE_ADMIN"),
                parameters.getClaims().getClaim("roles")
        );
    }

    @Test
    void generateToken_ShouldSetCorrectExpiration() {

        Instant before = Instant.now();

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        Instant after = Instant.now();

        JwtEncoderParameters parameters =
                captureJwtParameters();

        Instant expiresAt =
                parameters.getClaims().getExpiresAt();

        assertNotNull(expiresAt);

        assertFalse(
                expiresAt.isBefore(before.plusSeconds(expiration))
        );

        assertFalse(
                expiresAt.isAfter(after.plusSeconds(expiration))
        );
    }

    @Test
    void generateToken_ShouldIncludeIssuedAt() {

        Instant before = Instant.now();

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        Instant after = Instant.now();

        JwtEncoderParameters parameters =
                captureJwtParameters();

        Instant issuedAt =
                parameters.getClaims().getIssuedAt();

        assertNotNull(issuedAt);

        assertFalse(issuedAt.isBefore(before));

        assertFalse(issuedAt.isAfter(after));
    }

    @Test
    void generateToken_ShouldUseHS256Algorithm() {

        mockSuccessfulEncoding();

        jwtService.generateToken(staff);

        JwtEncoderParameters parameters =
                captureJwtParameters();

        assertEquals(
                "HS256",
                parameters.getJwsHeader().getAlgorithm().getName()
        );
    }

    private void mockSuccessfulEncoding() {

        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue())
                .thenReturn("mock-jwt-token");

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);
    }

    private JwtEncoderParameters captureJwtParameters() {

        org.mockito.ArgumentCaptor<JwtEncoderParameters> captor =
                org.mockito.ArgumentCaptor.forClass(
                        JwtEncoderParameters.class
                );

        verify(jwtEncoder).encode(captor.capture());

        return captor.getValue();
    }
}
