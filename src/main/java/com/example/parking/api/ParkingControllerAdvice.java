package com.example.parking.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ParkingControllerAdvice {

    @ExceptionHandler(ParkingException.class)
    public ResponseEntity<String> handleParkingException(ParkingException exception) {
        return ResponseEntity.status(exception.getStatus()).body(exception.getMessage());
    }
}