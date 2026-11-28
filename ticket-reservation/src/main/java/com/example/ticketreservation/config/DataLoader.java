package com.example.ticketreservation.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.example.ticketreservation.model.*;
import com.example.ticketreservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DataLoader implements CommandLineRunner {
    private final UserRepository users;
    private final EventRepository events;
    private final PasswordEncoder passwords;

    @Override
    public void run(String... args) {
        seedUser("admin", "admin123", "Lab Administrator", Role.ADMIN);
        AppUser organizer = seedUser("organizer", "organizer123", "Lab Organizer", Role.ORGANIZER);
        seedUser("customer", "customer123", "Lab Customer", Role.CUSTOMER);

        if (events.count() == 0 && organizer.role() == Role.ORGANIZER) {
            events.insert(new Event(null, "Campus Music Night", "Live music on campus", "Kelaniya",
                    LocalDateTime.now().plusMonths(3), 50, 50, new BigDecimal("1500.00"), organizer.id()));
            events.insert(new Event(null, "Community Theatre", "An evening performance", "Colombo",
                    LocalDateTime.now().plusMonths(4), 30, 30, new BigDecimal("1000.00"), organizer.id()));
        }
    }

    private AppUser seedUser(String username, String password, String fullName, Role role) {
        return users.findByUsername(username)
                .orElseGet(() -> users.insert(new AppUser(null, username, passwords.encode(password), fullName, role)));
    }
}
