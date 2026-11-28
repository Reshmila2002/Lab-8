package com.example.ticketreservation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.example.ticketreservation.model.Event;

public record EventResponse(String id, String name, String description, String venue,
                            LocalDateTime eventDate, int totalSeats, int availableSeats,
                            BigDecimal ticketPrice, String organizerId) {
    public static EventResponse from(Event event) {
        return new EventResponse(event.id(), event.name(), event.description(), event.venue(),
                event.eventDate(), event.totalSeats(), event.availableSeats(), event.ticketPrice(),
                event.organizerId());
    }
}
