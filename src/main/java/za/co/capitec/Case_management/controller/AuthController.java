package za.co.capitec.Case_management.controller;

import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.capitec.Case_management.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:8081")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login( @Valid @RequestBody LoginRequest request) {
        int xs = 3;
        return ResponseEntity.ok(
                authService.login(request)
        );
    }
}
