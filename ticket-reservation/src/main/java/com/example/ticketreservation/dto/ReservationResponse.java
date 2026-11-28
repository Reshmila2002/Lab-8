package com.example.ticketreservation.dto;

import java.math.BigDecimal;
import java.time.Instant;
import com.example.ticketreservation.model.Reservation;
import com.example.ticketreservation.model.ReservationStatus;

public record ReservationResponse(String id, String reservationCode, String eventId,
                                  String customerId, int seats, BigDecimal amount,
                                  ReservationStatus status, Instant createdAt) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(reservation.id(), reservation.reservationCode(),
                reservation.eventId(), reservation.customerId(), reservation.seats(),
                reservation.amount(), reservation.status(), reservation.createdAt());
    }
}
