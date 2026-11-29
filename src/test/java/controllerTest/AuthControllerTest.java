package controllerTest;

import za.co.capitec.Case_management.Controller.AuthController;
import za.co.capitec.Case_management.Services.AuthService;
import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private LoginRequest loginRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {

        loginRequest = new LoginRequest();

        loginRequest.setEmail("admin@test.com");
        loginRequest.setPassword("Password123");
        authResponse = mock(AuthResponse.class);
    }

    @Test
    void login_ShouldReturnSuccess_WhenCredentialsAreValid() {

        when(authService.login(loginRequest))
                .thenReturn(authResponse);

        ResponseEntity<AuthResponse> response =
                authController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(authResponse, response.getBody());

        verify(authService, times(1))
                .login(loginRequest);
    }

    @Test
    void login_ShouldCallAuthServiceOnce() {

        when(authService.login(loginRequest))
                .thenReturn(authResponse);

        authController.login(loginRequest);

        verify(authService, times(1))
                .login(loginRequest);
    }

    @Test
    void login_ShouldReturnAuthResponse() {

        when(authService.login(loginRequest))
                .thenReturn(authResponse);

        ResponseEntity<AuthResponse> response =
                authController.login(loginRequest);

        assertSame(authResponse, response.getBody());
    }

    @Test
    void login_ShouldNotCallServiceMoreThanOnce() {

        when(authService.login(loginRequest))
                .thenReturn(authResponse);

        authController.login(loginRequest);

        verify(authService, only())
                .login(loginRequest);
    }
}
