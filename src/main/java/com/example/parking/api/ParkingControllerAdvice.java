package com.example.parking.api;

import com.example.parking.api.data.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ParkingControllerAdvice {

    @ExceptionHandler(ParkingException.class)
    public ResponseEntity<ApiError> handleParkingException(ParkingException exception) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiError(exception.getMessage()));
    }
}