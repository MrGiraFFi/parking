package com.example.parking.service;

import com.example.parking.api.ParkingException;
import com.example.parking.api.data.ExitReceipt;
import com.example.parking.api.data.ParkingSpace;
import com.example.parking.api.data.ParkingStatus;
import com.example.parking.api.data.ParkingTicket;
import com.example.parking.domain.ParkingSession;
import com.example.parking.domain.ParkingSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

        List<ParkingSpace> spaces = new ArrayList<>();
        IntStream.rangeClosed(1, CAPACITY).forEach(i -> {
            ParkingSession occupied = activeSessions.stream().filter(session -> session.getSpaceNumber() == i).findFirst().orElse(null);
            ParkingSpace space = new ParkingSpace(i, occupied != null, occupied == null ? null : occupied.getRegisterNumber());
            spaces.add(space);
        });
        return new ParkingStatus(CAPACITY, activeSessions.size(), activeSessions.size() >= CAPACITY, spaces);
    }

    @Transactional
    public ParkingTicket park(String registerNumber, Integer spaceNumber) {
        String register = normalizeRegister(registerNumber);
        if (spaceNumber == null || spaceNumber < 1 || spaceNumber > CAPACITY) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Choose a parking space from 1 to " + CAPACITY + ".");
        }
        if (repository.findFirstByRegisterNumberIgnoreCaseAndExitTimeIsNull(register).isPresent()) {
            throw new ParkingException(HttpStatus.CONFLICT, "This car is already parked.");
        }
        if (repository.findAllByExitTimeIsNullOrderBySpaceNumberAsc().size() >= CAPACITY) {
            throw new ParkingException(HttpStatus.CONFLICT, "The parking garage is full.");
        }
        if (repository.findFirstBySpaceNumberAndExitTimeIsNull(spaceNumber).isPresent()) {
            throw new ParkingException(HttpStatus.CONFLICT, "Parking space " + spaceNumber + " is occupied.");
        }

        Instant entryTime = Instant.now();
        repository.save(new ParkingSession(register, spaceNumber, entryTime));
        return new ParkingTicket(register, spaceNumber, entryTime);
    }

    @Transactional
    public ExitReceipt exit(String registerNumber) {
        String register = normalizeRegister(registerNumber);
        ParkingSession session = repository.findFirstByRegisterNumberIgnoreCaseAndExitTimeIsNull(register).orElseThrow(() -> new ParkingException(HttpStatus.NOT_FOUND, "No parked car has that register."));

        Instant exitTime = Instant.now();
        Duration duration = Duration.between(session.getEntryTime(), exitTime);
        long amountCents = ParkingPricing.calculateCents(duration);
        session.complete(exitTime, amountCents);
        repository.save(session);

        long durationMinutes = duration.isNegative() || duration.isZero() ? 0 : (duration.getSeconds() + (duration.getNano() == 0 ? 59 : 60)) / 60;
        return new ExitReceipt(register, session.getSpaceNumber(), session.getEntryTime(), exitTime, durationMinutes, amountCents, BigDecimal.valueOf(amountCents, 2).toPlainString(), "EUR");
    }

    private String normalizeRegister(String registerNumber) {
        if (registerNumber == null || registerNumber.isBlank()) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Enter a register number.");
        }
        String register = registerNumber.trim().toUpperCase(Locale.ROOT);
        if (register.length() > 20) {
            throw new ParkingException(HttpStatus.BAD_REQUEST, "Register number must be 20 characters or fewer.");
        }
        return register;
    }
}