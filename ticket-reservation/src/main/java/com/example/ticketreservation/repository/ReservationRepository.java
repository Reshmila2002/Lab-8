package com.example.ticketreservation.repository;

import java.util.Collection;
import java.util.List;
import com.example.ticketreservation.model.Reservation;
import com.example.ticketreservation.model.ReservationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReservationRepository extends MongoRepository<Reservation, String> {
    List<Reservation> findByCustomerId(String customerId);
    List<Reservation> findByEventIdIn(Collection<String> eventIds);
    List<Reservation> findByStatus(ReservationStatus status);
    boolean existsByEventId(String eventId);
}
