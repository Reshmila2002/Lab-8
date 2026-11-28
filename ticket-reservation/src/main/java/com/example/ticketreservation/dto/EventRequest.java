package com.example.ticketreservation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

public record EventRequest(@NotBlank @Size(max = 120) String name,
                           @Size(max = 2000) String description,
                           @NotBlank @Size(max = 160) String venue,
                           @NotNull @Future LocalDateTime eventDate,
                           @Min(1) int totalSeats,
                           @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2)
                           BigDecimal ticketPrice) {}
