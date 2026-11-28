package com.example.ticketreservation.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.exception.ApiException;
import com.example.ticketreservation.model.*;
import com.example.ticketreservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservations;
    private final EventRepository eventRepository;
    private final EventService events;
    private final MongoTemplate mongo;

    public ReservationResponse book(ReservationRequest request, AppUser customer) {
        synchronized (events) {
            Event event = events.takeSeats(request.eventId(), request.seats());
            try {
                for (int attempt = 0; attempt < 3; attempt++) {
                    String code = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
                    var reservation = new Reservation(null, code, event.id(), customer.id(), request.seats(),
                            event.ticketPrice().multiply(BigDecimal.valueOf(request.seats())),
                            ReservationStatus.CONFIRMED, Instant.now());
                    try {
                        return ReservationResponse.from(reservations.insert(reservation));
                    } catch (DuplicateKeyException collision) {
                        if (attempt == 2) {
                            throw collision;
                        }
                    }
                }
                throw new IllegalStateException("Unable to generate a reservation code");
            } catch (RuntimeException failure) {
                events.releaseSeats(event.id(), request.seats());
                throw failure;
            }
        }
    }

    public List<ReservationResponse> mine(AppUser customer) {
        return responses(reservations.findByCustomerId(customer.id()));
    }

    public List<ReservationResponse> visibleTo(AppUser actor) {
        if (actor.role() == Role.ADMIN) {
            return responses(reservations.findAll());
        }
        var ids = eventRepository.findByOrganizerId(actor.id()).stream().map(Event::id).toList();
        return ids.isEmpty() ? List.of() : responses(reservations.findByEventIdIn(ids));
    }

    public ReservationResponse cancel(String id, AppUser actor) {
        synchronized (events) {
            Reservation current = reservations.findById(id)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reservation not found"));
            if (actor.role() != Role.ADMIN && !current.customerId().equals(actor.id())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own reservations");
            }
            Query confirmed = Query.query(Criteria.where("id").is(id).and("status").is(ReservationStatus.CONFIRMED));
            Reservation cancelled = mongo.findAndModify(confirmed,
                    new Update().set("status", ReservationStatus.CANCELLED),
                    FindAndModifyOptions.options().returnNew(true), Reservation.class);
            if (cancelled == null) {
                throw new ApiException(HttpStatus.CONFLICT, "Reservation is already cancelled");
            }
            try {
                events.releaseSeats(cancelled.eventId(), cancelled.seats());
            } catch (RuntimeException failure) {
                mongo.updateFirst(Query.query(Criteria.where("id").is(id)),
                        new Update().set("status", ReservationStatus.CONFIRMED), Reservation.class);
                throw failure;
            }
            return ReservationResponse.from(cancelled);
        }
    }

    private List<ReservationResponse> responses(List<Reservation> results) {
        return results.stream().map(ReservationResponse::from).toList();
    }
}
