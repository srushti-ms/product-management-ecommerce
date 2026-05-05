package com.example.ecommerce.component;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AccessTokenExpirationStrategy {
    @Getter
    @Value("${registration-token-expiry}")
    private Duration registrationTokenExpiry;

    @Getter
    @Value("${login-token-expiry}")
    private Duration loginTokenExpiry;
}
