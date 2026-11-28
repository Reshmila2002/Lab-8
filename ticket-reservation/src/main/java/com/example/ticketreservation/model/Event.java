package com.example.ticketreservation.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document("events")
public record Event(@Id String id, String name, String description, String venue,
                    LocalDateTime eventDate, int totalSeats, int availableSeats,
                    @Field(targetType = FieldType.DECIMAL128) BigDecimal ticketPrice,
                    @Indexed String organizerId) {}
