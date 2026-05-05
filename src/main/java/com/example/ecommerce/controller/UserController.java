package com.example.ecommerce.controller;

import com.example.ecommerce.dto.cart.CartResponseDto;
import com.example.ecommerce.dto.loginSignin.LoginRequestDTO;
import com.example.ecommerce.dto.loginSignin.LoginResponseDTO;
import com.example.ecommerce.dto.product.CartProductRequest;
import com.example.ecommerce.dto.product.ProductResponseDto;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> userLogin(@Valid @RequestBody LoginRequestDTO request,
                                                      HttpServletRequest servletRequest,
                                                      HttpServletResponse response){

        LoginResponseDTO token = userService.login(request);
        boolean secureCookie = servletRequest.isSecure();

        ResponseCookie accessCookie = ResponseCookie.from("accessToken", token.getAuthToken())
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/")
                .maxAge(60 * 60)
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", token.getRefreshToken())
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/")
                .maxAge(7L * 24 * 60 * 60)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return ResponseEntity.ok(token);
    }

    @PostMapping("/sign-up")
    public ResponseEntity<?> usersignup(@Valid @RequestBody LoginRequestDTO request){
        userService.signUp(request);
        return ResponseEntity.ok(Map.of(
                "message", "User registered successfully, please login"
        ));
    }

    @GetMapping("/cart/{user_id}")
    public ResponseEntity<CartResponseDto> cartItems(@PathVariable("user_id") Long userId){
        CartResponseDto response = userService.getCartItems(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/add/cart")
    public ResponseEntity<CartResponseDto> addToCart(@Valid @RequestBody CartProductRequest request){
        CartResponseDto response = userService.addProductToCart(request);
        return ResponseEntity.ok(response);
    }
}
