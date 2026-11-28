package com.example.ticketreservation.service;

import java.math.BigDecimal;
import com.example.ticketreservation.dto.StatsResponse;
import com.example.ticketreservation.model.*;
import com.example.ticketreservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository users;
    private final EventRepository events;
    private final ReservationRepository reservations;

    public StatsResponse stats() {
        var confirmed = reservations.findByStatus(ReservationStatus.CONFIRMED);
        long tickets = confirmed.stream().mapToLong(Reservation::seats).sum();
        BigDecimal revenue = confirmed.stream().map(Reservation::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new StatsResponse(users.count(), events.count(), tickets, revenue);
    }
}
