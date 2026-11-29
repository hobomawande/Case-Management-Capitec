package za.co.capitec.Case_management.Contracts;

import za.co.capitec.Case_management.dto.request.LoginRequest;
import za.co.capitec.Case_management.dto.response.AuthResponse;

public interface IAuthService {
    AuthResponse login(LoginRequest request);
}
