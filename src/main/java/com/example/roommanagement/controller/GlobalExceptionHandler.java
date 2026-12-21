package com.example.roommanagement.controller;

import com.example.roommanagement.Exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BookingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GeneralExceptionResponse handleBookingNotFound(BookingNotFoundException ex) {
        return new GeneralExceptionResponse("BOOKING_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(RoomNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GeneralExceptionResponse handleRoomNotFound(RoomNotFoundException ex) {
        return new GeneralExceptionResponse("ROOM_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(RoomNotAvailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public GeneralExceptionResponse handleRoomNotAvailable(RoomNotAvailableException ex) {
        return new GeneralExceptionResponse("ROOM_NOT_AVAILABLE", ex.getMessage());
    }

    @ExceptionHandler(BookingAlreadyExists.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public GeneralExceptionResponse handleBookingAlreadyExists(BookingAlreadyExists ex) {
        return new GeneralExceptionResponse("DUPLICATE_BOOKING", ex.getMessage());
    }

    @ExceptionHandler(InvalidBookingInformation.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public GeneralExceptionResponse handleInvalidBookingInformation(InvalidBookingInformation ex) {
        return new GeneralExceptionResponse("INVALID_BOOKING_INFORMATION", ex.getMessage());
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public GeneralExceptionResponse handleInvalidStatusTransition(InvalidStatusTransitionException ex) {
        return new GeneralExceptionResponse("INVALID_STATUS_TRANSITION", ex.getMessage());
    }

    @ExceptionHandler(LostAndFoundNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GeneralExceptionResponse handleLostAndFoundNotFound(LostAndFoundNotFoundException ex) {
        return new GeneralExceptionResponse("LOST_AND_FOUND_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public GeneralExceptionResponse handleGenericException(Exception ex) {
        return new GeneralExceptionResponse("INTERNAL_SERVER_ERROR", ex.getMessage());
    }
}
