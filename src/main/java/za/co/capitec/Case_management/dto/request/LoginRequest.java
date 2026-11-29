package za.co.capitec.Case_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

        @NotBlank
        @Email
        String email;

        @NotBlank
        String password;

}
