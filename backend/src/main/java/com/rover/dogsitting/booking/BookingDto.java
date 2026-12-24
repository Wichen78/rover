package com.rover.dogsitting.booking;

import com.rover.dogsitting.user.UserDto;

import java.time.LocalDateTime;

public record BookingDto(Long id, UserDto owner, UserDto sitter,
                         LocalDateTime startAt, LocalDateTime endAt, BookingStatus status) {

    public static BookingDto from(Booking b) {
        return new BookingDto(
                b.getId(),
                UserDto.from(b.getOwner()),
                UserDto.from(b.getSitter()),
                b.getStartAt(),
                b.getEndAt(),
                b.getStatus());
    }
}
