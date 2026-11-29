package za.co.capitec.Case_management.Services;


import za.co.capitec.Case_management.Contracts.IJwtService;
import za.co.capitec.Case_management.Staff.StaffUser;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class JwtService implements IJwtService {

    private final JwtEncoder jwtEncoder;
    private final long expiration;

    public JwtService( JwtEncoder jwtEncoder, @Value("${app.security.jwt.expiration:900}") long expiration) {

        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    public String generateToken(StaffUser staff) {

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expiration);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("capitec-booking-system")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(staff.getEmail())
                .claim("staffId", staff.getId().toString())
                .claim("fullName", staff.getFullName())
                .claim("roles", List.of(
                        "ROLE_" + staff.getRole().name()
                ))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
