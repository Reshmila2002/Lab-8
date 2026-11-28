package com.example.ticketreservation.repository;

import java.util.List;
import com.example.ticketreservation.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EventRepository extends MongoRepository<Event, String> {
    List<Event> findByNameContainingIgnoreCase(String name);
    List<Event> findByOrganizerId(String organizerId);
}
