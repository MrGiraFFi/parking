package com.example.parking.api.data;

import java.time.Instant;

public record ParkingTicket(String registrationNumber, int spaceNumber, Instant entryTime) {
}
