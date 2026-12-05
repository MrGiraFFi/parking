package com.example.parking;

import com.example.parking.service.ParkingPricing;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParkingPricingTest {

    @Test
    void chargesForEachStartedTenMinuteInterval() {
        assertEquals(0, ParkingPricing.calculateCents(Duration.ZERO));
        assertEquals(50, ParkingPricing.calculateCents(Duration.ofMinutes(1)));
        assertEquals(50, ParkingPricing.calculateCents(Duration.ofMinutes(10)));
        assertEquals(100, ParkingPricing.calculateCents(Duration.ofMinutes(10).plusNanos(1)));
    }

    @Test
    void appliesLowerRateOnlyAfterFirstThreeHours() {
        assertEquals(900, ParkingPricing.calculateCents(Duration.ofHours(3)));
        assertEquals(930, ParkingPricing.calculateCents(Duration.ofHours(3).plusSeconds(1)));
        assertEquals(1080, ParkingPricing.calculateCents(Duration.ofHours(4)));
    }
}