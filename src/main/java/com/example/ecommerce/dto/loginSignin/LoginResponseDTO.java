package com.example.ecommerce.dto.loginSignin;

import lombok.Data;

@Data
public class LoginResponseDTO {
    String authToken;
    String refreshToken;
}
