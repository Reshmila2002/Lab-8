package com.example.ticketreservation.controller;

import java.security.Principal;
import java.util.List;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservations;
    private final AuthService auth;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponse book(@Valid @RequestBody ReservationRequest request, Principal principal) {
        return reservations.book(request, auth.user(principal.getName()));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<ReservationResponse> mine(Principal principal) {
        return reservations.mine(auth.user(principal.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public List<ReservationResponse> list(Principal principal) {
        return reservations.visibleTo(auth.user(principal.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ReservationResponse cancel(@PathVariable String id, Principal principal) {
        return reservations.cancel(id, auth.user(principal.getName()));
    }
}
