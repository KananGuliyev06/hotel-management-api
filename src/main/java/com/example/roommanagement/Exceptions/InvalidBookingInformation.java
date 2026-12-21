package com.example.roommanagement.Exceptions;

public class InvalidBookingInformation extends RuntimeException {
    public InvalidBookingInformation(String message) {
        super(message);
    }
}
