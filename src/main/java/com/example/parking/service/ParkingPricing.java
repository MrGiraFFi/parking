package com.example.parking.service;

import java.time.Duration;

public final class ParkingPricing {

    private static final Duration BILLING_INTERVAL = Duration.ofMinutes(10);
    private static final Duration FIRST_TIER = Duration.ofHours(3);
    private static final long FIRST_TIER_CENTS = 50;
    private static final long LATER_TIER_CENTS = 30;

    private ParkingPricing() {
    }

    public static long calculateCents(Duration duration) {
        if (duration.isNegative() || duration.isZero()) {
            return 0;
        }
        if (duration.compareTo(FIRST_TIER) <= 0) {
            return startedIntervals(duration) * FIRST_TIER_CENTS;
        }

        Duration laterDuration = duration.minus(FIRST_TIER);
        return startedIntervals(FIRST_TIER) * FIRST_TIER_CENTS
                + startedIntervals(laterDuration) * LATER_TIER_CENTS;
    }

    private static long startedIntervals(Duration duration) {
        long intervals = duration.getSeconds() / BILLING_INTERVAL.getSeconds();
        if (duration.getSeconds() % BILLING_INTERVAL.getSeconds() != 0 || duration.getNano() > 0) {
            intervals++;
        }
        return intervals;
    }
}