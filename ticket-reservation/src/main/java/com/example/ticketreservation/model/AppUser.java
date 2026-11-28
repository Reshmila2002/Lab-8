package com.example.ticketreservation.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public record AppUser(@Id String id, @Indexed(unique = true) String username, String password,
                      String fullName, Role role) {}
