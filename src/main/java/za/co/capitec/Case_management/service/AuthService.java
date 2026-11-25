package za.co.capitec.Case_management.service;

import za.co.capitec.Case_management.repository.StaffRepository;
import za.co.capitec.Case_management.staff.StaffUser;
import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StaffRepository staffRepository;
    private final JwtService jwtService;
    private final long expiration;

    public AuthService(
            AuthenticationManager authenticationManager,
            StaffRepository staffRepository,
            JwtService jwtService,
            @Value("${app.security.jwt.expiration:900}")
            long expiration) {

        this.authenticationManager = authenticationManager;
        this.staffRepository = staffRepository;
        this.jwtService = jwtService;
        this.expiration = expiration;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        StaffUser staff = staffRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        String token = jwtService.generateToken(staff);

        return new AuthResponse(
                token,
                "Bearer",
                Instant.now().plusSeconds(expiration),
                staff.getId(),
                staff.getFullName(),
                staff.getEmail(),
                staff.getRole().name()
        );
    }
}
