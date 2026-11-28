package com.example.ticketreservation.dto;

import com.example.ticketreservation.model.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(@NotBlank @Size(max = 80) String username,
                              @NotBlank @Size(min = 6, max = 72) String password,
                              @NotBlank @Size(max = 120) String fullName, Role role) {}
