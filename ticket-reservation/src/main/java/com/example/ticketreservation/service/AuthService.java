package com.example.ticketreservation.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.exception.ApiException;
import com.example.ticketreservation.model.*;
import com.example.ticketreservation.repository.UserRepository;
import com.example.ticketreservation.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authentication;
    private final JwtService jwt;

    public UserResponse register(RegisterRequest request) {
        if (request.role() != null && request.role() != Role.CUSTOMER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Public registration is limited to customers");
        }
        return createUser(request, Role.CUSTOMER);
    }

    public UserResponse createUser(RegisterRequest request, Role defaultRole) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes");
        }
        Role role = request.role() == null ? defaultRole : request.role();
        try {
            return UserResponse.from(users.insert(new AppUser(null, request.username(),
                    passwords.encode(request.password()), request.fullName(), role)));
        } catch (DuplicateKeyException exception) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }
    }

    public AuthResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Invalid username or password");
        }
        var principal = authentication.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(), request.password()));
        AppUser user = user(principal.getName());
        return new AuthResponse(jwt.issue(user.username()), "Bearer", jwt.expirationMs(),
                user.username(), user.fullName(), user.role());
    }

    public AppUser user(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
    }

    public List<UserResponse> listUsers() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }
}
