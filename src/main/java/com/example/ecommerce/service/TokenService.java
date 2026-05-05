package com.example.ecommerce.service;

import com.example.ecommerce.component.AccessTokenExpirationStrategy;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class TokenService {
    private final AccessTokenExpirationStrategy accessTokenExpirationStrategy;

    public TokenService(AccessTokenExpirationStrategy accessTokenExpirationStrategy){
        this.accessTokenExpirationStrategy = accessTokenExpirationStrategy;
    }

    @Value("${jwt.secret-key}")
    private String SECRET;

    public String generateAccessToken(String email, Map<String, Object> claims){
        return Jwts.builder()
                .setSubject(email)
                .addClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() +
                                accessTokenExpirationStrategy.getLoginTokenExpiry().toMillis())
                )
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();


    }

    public String generateRefreshToken(){
        return UUID.randomUUID().toString();
    }



}
