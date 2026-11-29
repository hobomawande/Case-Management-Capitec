package za.co.capitec.Case_management.Services;

import lombok.extern.slf4j.Slf4j;
import za.co.capitec.Case_management.Contracts.IAuthService;
import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
public class AuthService implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final IStaffRepository iStaffRepository;
    private final JwtService jwtService;
    private final long expiration;

    public AuthService(
            AuthenticationManager authenticationManager,
            IStaffRepository iStaffRepository,
            JwtService jwtService,
            @Value("${app.security.jwt.expiration:900}")
            long expiration) {

        this.authenticationManager = authenticationManager;
        this.iStaffRepository = iStaffRepository;
        this.jwtService = jwtService;
        this.expiration = expiration;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim();
        log.info("*** authenticating a user *****");
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        StaffUser staff = iStaffRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );
        log.info("*** generating json web token for the session ****");
        String token = jwtService.generateToken(staff);
        log.info("==== Completed operation : login === ");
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
