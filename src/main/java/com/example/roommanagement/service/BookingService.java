package com.example.roommanagement.service;

import com.example.roommanagement.Exceptions.*;
import com.example.roommanagement.entity.BookingEntity;
import com.example.roommanagement.entity.RoomEntity;
import com.example.roommanagement.enums.BookingStatus;
import com.example.roommanagement.enums.RoomStatus;
import com.example.roommanagement.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomService roomService;

    public BookingEntity getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking with id " + id + " not found"));
    }

    @Transactional
    public BookingEntity createBooking(BookingEntity booking) {
        if (booking.getRoomId() == null) {
            throw new InvalidBookingInformation("Room ID is required");
        }
        if (booking.getCustomerFirstName() == null || booking.getCustomerFirstName().isBlank()
                || booking.getCustomerLastName() == null || booking.getCustomerLastName().isBlank()
                || booking.getCustomerEmail() == null || booking.getCustomerEmail().isBlank()
                || booking.getCustomerPhone() == null || booking.getCustomerPhone().isBlank()) {
            throw new InvalidBookingInformation("Customer information is required");
        }
        if (booking.getCheckInDate() == null || booking.getCheckOutDate() == null) {
            throw new InvalidBookingInformation("Check-in and check-out dates are required");
        }
        if (booking.getCheckInDate().isBefore(LocalDate.now())) {
            throw new InvalidBookingInformation("Check-in date cannot be in the past");
        }
        if (!booking.getCheckInDate().isBefore(booking.getCheckOutDate())) {
            throw new InvalidBookingInformation("Check-in date must be before check-out date");
        }
        if (booking.getNumberOfGuests() == null || booking.getNumberOfGuests() <= 0) {
            throw new InvalidBookingInformation("Number of guests must be greater than zero");
        }

        RoomEntity room = roomService.getRoomById(booking.getRoomId());
        if (room.getRoomStatus() != RoomStatus.AVAILABLE) {
            throw new RoomNotAvailableException("Room with id " + room.getRoomId() + " is not available");
        }
        if (booking.getNumberOfGuests() > room.getRoomCapacity()) {
            throw new InvalidBookingInformation("Number of guests exceeds room capacity of " + room.getRoomCapacity());
        }

        boolean hasOverlap = bookingRepository.findAll().stream()
                .filter(b -> b.getRoomId().equals(booking.getRoomId()))
                .filter(b -> b.getBookingStatus() == BookingStatus.BOOKED || b.getBookingStatus() == BookingStatus.CHECKED_IN)
                .anyMatch(b -> booking.getCheckInDate().isBefore(b.getCheckOutDate())
                        && booking.getCheckOutDate().isAfter(b.getCheckInDate()));

        if (hasOverlap) {
            throw new BookingAlreadyExists("Room with id " + booking.getRoomId() + " already has a booking for the selected dates");
        }

        booking.setBookingStatus(BookingStatus.BOOKED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public BookingEntity cancelBooking(Long id) {
        BookingEntity booking = getBookingById(id);
        if (booking.getBookingStatus() == BookingStatus.CANCELLED
                || booking.getBookingStatus() == BookingStatus.CHECKED_OUT) {
            throw new InvalidStatusTransitionException("Booking with status " + booking.getBookingStatus() + " cannot be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        RoomEntity room = roomService.getRoomById(booking.getRoomId());
        if (room.getRoomStatus() != RoomStatus.MAINTENANCE) {
            boolean hasOtherActive = bookingRepository.findAll().stream()
                    .filter(b -> !b.getBookingId().equals(booking.getBookingId()))
                    .filter(b -> b.getRoomId().equals(booking.getRoomId()))
                    .filter(b -> b.getBookingStatus() == BookingStatus.BOOKED || b.getBookingStatus() == BookingStatus.CHECKED_IN)
                    .anyMatch(b -> booking.getCheckInDate().isBefore(b.getCheckOutDate())
                            && booking.getCheckOutDate().isAfter(b.getCheckInDate()));

            if (!hasOtherActive) {
                room.setRoomStatus(RoomStatus.AVAILABLE);
            }
        }

        return booking;
    }

    @Transactional
    public BookingEntity checkIn(Long id) {
        BookingEntity booking = getBookingById(id);
        if (booking.getBookingStatus() != BookingStatus.BOOKED) {
            throw new InvalidStatusTransitionException("Only bookings with BOOKED status can be checked in");
        }
        if (LocalDate.now().isBefore(booking.getCheckInDate())) {
            throw new InvalidBookingInformation("Cannot check in before the check-in date: " + booking.getCheckInDate());
        }

        RoomEntity room = roomService.getRoomById(booking.getRoomId());
        if (room.getRoomStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room with id " + room.getRoomId() + " is under maintenance");
        }

        booking.setBookingStatus(BookingStatus.CHECKED_IN);
        room.setRoomStatus(RoomStatus.OCCUPIED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public BookingEntity checkOut(Long id) {
        BookingEntity booking = getBookingById(id);
        if (booking.getBookingStatus() != BookingStatus.CHECKED_IN) {
            throw new InvalidStatusTransitionException("Only bookings with CHECKED_IN status can be checked out");
        }

        booking.setBookingStatus(BookingStatus.CHECKED_OUT);
        RoomEntity room = roomService.getRoomById(booking.getRoomId());
        if (room.getRoomStatus() != RoomStatus.MAINTENANCE) {
            room.setRoomStatus(RoomStatus.AVAILABLE);
        }
        return bookingRepository.save(booking);
    }

    public List<BookingEntity> filterBookings(
            String customerEmail,
            String customerFirstName,
            String customerLastName,
            Long roomId,
            BookingStatus status,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        return bookingRepository.findAll().stream()
                .filter(b -> customerEmail == null ||
                        (b.getCustomerEmail() != null && b.getCustomerEmail().equalsIgnoreCase(customerEmail)))
                .filter(b -> customerFirstName == null ||
                        (b.getCustomerFirstName() != null && b.getCustomerFirstName().equalsIgnoreCase(customerFirstName)))
                .filter(b -> customerLastName == null ||
                        (b.getCustomerLastName() != null && b.getCustomerLastName().equalsIgnoreCase(customerLastName)))
                .filter(b -> roomId == null ||
                        (b.getRoomId() != null && b.getRoomId().equals(roomId)))
                .filter(b -> status == null || b.getBookingStatus() == status)
                .filter(b -> checkInDate == null ||
                        (b.getCheckInDate() != null && b.getCheckInDate().equals(checkInDate)))
                .filter(b -> checkOutDate == null ||
                        (b.getCheckOutDate() != null && b.getCheckOutDate().equals(checkOutDate)))
                .collect(Collectors.toList());
    }
}
