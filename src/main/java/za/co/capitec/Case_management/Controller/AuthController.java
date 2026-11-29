package za.co.capitec.Case_management.Controller;

import lombok.extern.slf4j.Slf4j;
import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.Services.AuthService;
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login( @Valid @RequestBody LoginRequest request) {
        log.info("==== Starting operation : login === ");
        return ResponseEntity.ok(
                authService.login(request)
        );
    }
}
