package com.example.ticketreservation.repository;

import java.util.Optional;
import com.example.ticketreservation.model.AppUser;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<AppUser, String> {
    Optional<AppUser> findByUsername(String username);
}
