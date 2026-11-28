package com.example.ticketreservation.controller;

import java.security.Principal;
import java.util.List;
import com.example.ticketreservation.dto.*;
import com.example.ticketreservation.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService events;
    private final AuthService auth;

    @GetMapping
    public List<EventResponse> list(@RequestParam(required = false) String search) {
        return events.list(search);
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable String id) {
        return EventResponse.from(events.find(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public EventResponse create(@Valid @RequestBody EventRequest request, Principal principal) {
        return events.create(request, auth.user(principal.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public EventResponse update(@PathVariable String id, @Valid @RequestBody EventRequest request,
                                Principal principal) {
        return events.update(id, request, auth.user(principal.getName()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable String id) {
        events.delete(id);
    }
}
