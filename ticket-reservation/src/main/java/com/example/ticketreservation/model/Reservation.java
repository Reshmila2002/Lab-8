package com.example.ticketreservation.model;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document("reservations")
public record Reservation(@Id String id, @Indexed(unique = true) String reservationCode,
                          @Indexed String eventId, @Indexed String customerId, int seats,
                          @Field(targetType = FieldType.DECIMAL128) BigDecimal amount,
                          ReservationStatus status, Instant createdAt) {}
