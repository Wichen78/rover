package com.rover.dogsitting.booking;

import com.rover.dogsitting.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingRepository bookings;
    private final UserRepository users;

    @PostMapping
    public Booking create(@RequestBody CreateBooking r, Authentication auth) {
        Long ownerId = (Long) auth.getPrincipal();
        Booking b = new Booking();
        b.setOwner(users.getReferenceById(ownerId));
        b.setSitter(users.getReferenceById(r.sitterId()));
        b.setStartAt(r.startAt());
        b.setEndAt(r.endAt());
        return bookings.save(b);
    }

    @GetMapping("/mine")
    public List<Booking> mine(Authentication auth) {
        Long id = (Long) auth.getPrincipal();
        return bookings.findByOwnerIdOrSitterId(id, id);
    }

    @PatchMapping("/{id}/status")
    public Booking updateStatus(@PathVariable Long id, @RequestParam BookingStatus status,
                                Authentication auth) {
        Booking b = bookings.findById(id).orElseThrow();
        if (!b.getSitter().getId().equals(auth.getPrincipal()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        b.setStatus(status);
        return bookings.save(b);
    }

    public record CreateBooking(Long sitterId, LocalDateTime startAt, LocalDateTime endAt) {
    }
}
