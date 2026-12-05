package com.example.parking.service;

import com.example.parking.ParkingDtos.ExitReceipt;
import com.example.parking.ParkingDtos.ParkingSpace;
import com.example.parking.ParkingDtos.ParkingStatus;
import com.example.parking.ParkingDtos.ParkingTicket;
import com.example.parking.api.ParkingException;
import com.example.parking.domain.ParkingSession;
import com.example.parking.domain.ParkingSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

@Service
public class ParkingService {

    public static final int CAPACITY = 5;

    private final ParkingSessionRepository repository;

    public ParkingService(ParkingSessionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ParkingStatus status() {
        List<ParkingSession> activeSessions = repository.findAllByExitTimeIsNullOrderBySpaceNumberAsc();
        Map<Integer, ParkingSession> occupiedSpaces = new HashMap<>();
        activeSessions.forEach(session -> occupiedSpaces.put(session.getSpaceNumber(), session));

        List<ParkingSpace> spaces = IntStream.rangeClosed(1, CAPACITY).mapToObj(number -> {
            ParkingSession session = occupiedSpaces.get(number);
            return new ParkingSpace(number, session != null, session == null ? null : session.getRegistrationNumber());
        }).toList();
        return new ParkingStatus(CAPACITY, activeSessions.size(), activeSessions.size() >= CAPACITY, spaces);
    }

    @Transactional
    public ParkingTicket park(String registrationNumber, Integer spaceNumber) {
        String registration = normalizeRegistration(registrationNumber);
        if (spaceNumber == null || spaceNumber < 1 || spaceNumber > CAPACITY) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Choose a parking space from 1 to " + CAPACITY + ".");
        }
        if (repository.findFirstByRegistrationNumberIgnoreCaseAndExitTimeIsNull(registration).isPresent()) {
            throw new ParkingException(HttpStatus.CONFLICT, "This car is already parked.");
        }
        if (repository.findAllByExitTimeIsNullOrderBySpaceNumberAsc().size() >= CAPACITY) {
            throw new ParkingException(HttpStatus.CONFLICT, "The parking garage is full.");
        }
        if (repository.findFirstBySpaceNumberAndExitTimeIsNull(spaceNumber).isPresent()) {
            throw new ParkingException(HttpStatus.CONFLICT, "Parking space " + spaceNumber + " is occupied.");
        }

        Instant entryTime = Instant.now();
        repository.save(new ParkingSession(registration, spaceNumber, entryTime));
        return new ParkingTicket(registration, spaceNumber, entryTime);
    }

    @Transactional
    public ExitReceipt exit(String registrationNumber) {
        String registration = normalizeRegistration(registrationNumber);
        ParkingSession session = repository.findFirstByRegistrationNumberIgnoreCaseAndExitTimeIsNull(registration).orElseThrow(() -> new ParkingException(HttpStatus.NOT_FOUND, "No parked car has that registration."));

        Instant exitTime = Instant.now();
        Duration duration = Duration.between(session.getEntryTime(), exitTime);
        long amountCents = ParkingPricing.calculateCents(duration);
        session.complete(exitTime, amountCents);
        repository.save(session);

        long durationMinutes = duration.isNegative() || duration.isZero() ? 0 : (duration.getSeconds() + (duration.getNano() == 0 ? 59 : 60)) / 60;
        return new ExitReceipt(registration, session.getSpaceNumber(), session.getEntryTime(), exitTime, durationMinutes, amountCents, BigDecimal.valueOf(amountCents, 2).toPlainString(), "EUR");
    }

    private String normalizeRegistration(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.isBlank()) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Enter a registration number.");
        }
        String registration = registrationNumber.trim().toUpperCase(Locale.ROOT);
        if (registration.length() > 20) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Registration number must be 20 characters or fewer.");
        }
        return registration;
    }
}