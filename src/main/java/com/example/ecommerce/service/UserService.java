package com.example.ecommerce.service;

import com.example.ecommerce.dto.cart.CartItemDto;
import com.example.ecommerce.dto.cart.CartResponseDto;
import com.example.ecommerce.dto.loginSignin.LoginRequestDTO;
import com.example.ecommerce.dto.loginSignin.LoginResponseDTO;
import com.example.ecommerce.dto.product.CartProductRequest;
import com.example.ecommerce.dto.product.ProductItemsDto;
import com.example.ecommerce.dto.product.ProductResponseDto;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.CartItems;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.RefreshToken;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.entity.UserCredentials;
import com.example.ecommerce.entity.UserRole;
import com.example.ecommerce.enums.Role;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.RefreshTokenRepository;
import com.example.ecommerce.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;


    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService,
                       RefreshTokenRepository refreshTokenRepository,
                       CartRepository cartRepository,
                       ProductRepository productRepository){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public LoginResponseDTO login(LoginRequestDTO request){
        User user = userRepository.findByEmailId(request.getEmailId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        UserCredentials credentials = user.getCredentials();

        if(!passwordEncoder.matches(request.getPassword(), credentials.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().getName());
        claims.put("userId", user.getId());

        String authToken = tokenService.generateAccessToken(request.getEmailId(), claims);

        String refreshToken = tokenService.generateRefreshToken();

        RefreshToken token = new RefreshToken();
        token.setToken(refreshToken);
        token.setUser(user);
        token.setCreatedAt(Instant.now());
        token.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60));
        refreshTokenRepository.save(token);

        LoginResponseDTO response = new LoginResponseDTO();
        response.setAuthToken(authToken);
        response.setRefreshToken(refreshToken);

        return response;
    }

    public void signUp(LoginRequestDTO request){
        if(userRepository.findByEmailId(request.getEmailId()).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }

        User user = new User();
        user.setEmailId(request.getEmailId());
        user.setCreatedAt(Instant.now());

        UserCredentials credentials = new UserCredentials();
        credentials.setUser(user);
        credentials.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        user.setCredentials(credentials);

        UserRole role = new UserRole();
        role.setName(Role.USER);
        role.setUser(user);

        user.setRole(role);

        Cart cart = new Cart();
        cart.setUser(user);
        user.setCart(cart);

        userRepository.save(user);
    }

    @Transactional
    public CartResponseDto addProductToCart(CartProductRequest request){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        String email = user.getEmailId();

        if (request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
        }

        User managerUser = userRepository.findByEmailId(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Cart cart = managerUser.getCart();
        if (cart == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart not found for user");
        }

        CartItems item = new CartItems();
        item.setCart(cart);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (product.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Out of stock");
        }
        if (request.getQuantity() > product.getStock()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only " + product.getStock() + " available"
            );
        }

        item.setQuantity(request.getQuantity());

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }
        cart.getItems().add(item);

        item.setCart(cart);
        item.setProduct(product);

        cartRepository.save(cart);

        return getCartItems(user.getId());
    }

    @Transactional
    public CartResponseDto getCartItems(Long userId){

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User principalUser = (User) auth.getPrincipal();
        String email = principalUser.getEmailId();


        User user = userRepository.findByEmailId(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!user.getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own cart");
        }

        Cart cart = user.getCart();
        if (cart == null || cart.getItems() == null) {
            CartResponseDto response = new CartResponseDto();
            response.setCartItems(List.of());
            return response;
        }
        List<CartItems> items = cart.getItems();

        Map<Product, Integer> cartProducts = items.stream()
                .collect(Collectors.toMap(CartItems::getProduct, CartItems::getQuantity, Integer::sum));


        List<CartItemDto> cartItemDtos = cartProducts.entrySet().stream()
                .map(entry -> mapToDto(entry.getKey(), entry.getValue()))
                .toList();

        CartResponseDto response = new CartResponseDto();
        response.setCartItems(cartItemDtos);
        return response;

    }

    public CartItemDto mapToDto(Product product, Integer quantity){
        CartItemDto dto = new CartItemDto();
        dto.setQuantity(quantity);
        dto.setAmount(product.getPrice());
        dto.setProductName(product.getProductName());
        dto.setTotalAmount(quantity* product.getPrice());
        dto.setProductId(product.getProductId());
        return dto;
    }


//    public ProductResponseDto deleteProductFromCart(ProductItemsDto request){
//
//
//    }
}

