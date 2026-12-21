package com.example.roommanagement.controller;

import com.example.roommanagement.entity.BookingEntity;
import com.example.roommanagement.enums.BookingStatus;
import com.example.roommanagement.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingEntity createBooking(@RequestBody BookingEntity bookingEntity) {
        return bookingService.createBooking(bookingEntity);
    }

    @GetMapping("/{id}")
    public BookingEntity findById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @GetMapping
    public List<BookingEntity> getBookings(
            @RequestParam(required = false) String customerEmail,
            @RequestParam(required = false) String customerFirstName,
            @RequestParam(required = false) String customerLastName,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) LocalDate checkInDate,
            @RequestParam(required = false) LocalDate checkOutDate
    ) {
        return bookingService.filterBookings(
                customerEmail,
                customerFirstName,
                customerLastName,
                roomId,
                status,
                checkInDate,
                checkOutDate
        );
    }

    @PatchMapping("/{id}/cancel")
    public BookingEntity cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @PatchMapping("/{id}/check-in")
    public BookingEntity checkIn(@PathVariable Long id) {
        return bookingService.checkIn(id);
    }

    @PatchMapping("/{id}/check-out")
    public BookingEntity checkOut(@PathVariable Long id) {
        return bookingService.checkOut(id);
    }
}
