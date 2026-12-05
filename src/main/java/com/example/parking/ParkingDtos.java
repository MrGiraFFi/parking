package com.example.parking;

import java.time.Instant;
import java.util.List;

public final class ParkingDtos {

    private ParkingDtos() {
    }

    public record ParkingStatus(int capacity, int occupied, boolean full, List<ParkingSpace> spaces) {
    }

    public record ParkingSpace(int number, boolean occupied, String registrationNumber) {
    }

    public record EntryRequest(String registrationNumber, Integer spaceNumber) {
    }

    public record ParkingTicket(String registrationNumber, int spaceNumber, Instant entryTime) {
    }

    public record ExitRequest(String registrationNumber) {
    }

    public record ExitReceipt(String registrationNumber, int spaceNumber, Instant entryTime, Instant exitTime,
                              long durationMinutes, long amountCents, String amount, String currency) {
    }
}