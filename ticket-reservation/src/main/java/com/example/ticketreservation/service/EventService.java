package com.example.ticketreservation.service;

import java.time.LocalDateTime;
import java.util.List;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.exception.ApiException;
import com.example.ticketreservation.model.*;
import com.example.ticketreservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository events;
    private final ReservationRepository reservations;
    private final MongoTemplate mongo;

    public List<EventResponse> list(String search) {
        var matches = search == null || search.isBlank()
                ? events.findAll() : events.findByNameContainingIgnoreCase(search);
        return matches.stream().map(EventResponse::from).toList();
    }

    public Event find(String id) {
        return events.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    public EventResponse create(EventRequest request, AppUser actor) {
        return EventResponse.from(events.insert(new Event(null, request.name(), request.description(),
                request.venue(), request.eventDate(), request.totalSeats(), request.totalSeats(),
                request.ticketPrice(), actor.id())));
    }

    public synchronized EventResponse update(String id, EventRequest request, AppUser actor) {
        Event current = find(id);
        if (actor.role() != Role.ADMIN && !current.organizerId().equals(actor.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only edit your own events");
        }
        int booked = current.totalSeats() - current.availableSeats();
        if (request.totalSeats() < booked) {
            throw new ApiException(HttpStatus.CONFLICT, "Total seats cannot be less than booked seats");
        }
        return EventResponse.from(events.save(new Event(id, request.name(), request.description(),
                request.venue(), request.eventDate(), request.totalSeats(), request.totalSeats() - booked,
                request.ticketPrice(), current.organizerId())));
    }

    public synchronized void delete(String id) {
        find(id);
        if (reservations.existsByEventId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Event has reservation history");
        }
        events.deleteById(id);
    }

    public Event takeSeats(String id, int seats) {
        Query query = Query.query(Criteria.where("id").is(id).and("availableSeats").gte(seats)
                .and("eventDate").gt(LocalDateTime.now()));
        Event updated = mongo.findAndModify(query, new Update().inc("availableSeats", -seats),
                FindAndModifyOptions.options().returnNew(true), Event.class);
        if (updated == null) {
            Event event = find(id);
            String message = event.eventDate().isAfter(LocalDateTime.now())
                    ? "Not enough available seats" : "This event has already started";
            throw new ApiException(HttpStatus.CONFLICT, message);
        }
        return updated;
    }

    public void releaseSeats(String id, int seats) {
        var result = mongo.updateFirst(Query.query(Criteria.where("id").is(id)),
                new Update().inc("availableSeats", seats), Event.class);
        if (result.getMatchedCount() != 1) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
    }
}
