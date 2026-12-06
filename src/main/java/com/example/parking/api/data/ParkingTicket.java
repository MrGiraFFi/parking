package com.example.parking.api.data;

import java.time.Instant;

public record ParkingTicket(String registerNumber, int spaceNumber, Instant entryTime) {
}
