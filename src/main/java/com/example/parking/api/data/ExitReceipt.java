package com.example.parking.api.data;

import java.time.Instant;

public record ExitReceipt(String registerNumber, int spaceNumber, Instant entryTime, Instant exitTime,
                          long durationMinutes, long amountCents, String amount, String currency) {
}
