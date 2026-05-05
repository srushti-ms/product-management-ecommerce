package com.example.ecommerce.dto.loginSignin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {
    @NotBlank(message = "emailId is required")
    @Email(message = "emailId must be a valid email")
    private String emailId;

    @NotBlank(message = "password is required")
    private String password;
}
