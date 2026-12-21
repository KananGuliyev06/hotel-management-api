package com.example.roommanagement.Exceptions;

public class BookingAlreadyExists extends RuntimeException {
    public BookingAlreadyExists(String message) {
        super(message);
    }
}
