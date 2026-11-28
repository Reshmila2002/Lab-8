package com.example.ticketreservation.controller;

import java.util.List;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.model.Role;
import com.example.ticketreservation.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
    private final AuthService auth;
    private final AdminService admin;

    @GetMapping("/users")
    public List<UserResponse> users() {
        return auth.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody RegisterRequest request) {
        return auth.createUser(request, Role.CUSTOMER);
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return admin.stats();
    }
}
