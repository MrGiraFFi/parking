package com.example.parking.service;

import com.example.parking.api.ParkingException;
import com.example.parking.domain.ParkingSession;
import com.example.parking.domain.ParkingSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ParkingService {

    public static final int CAPACITY = 5;

    private final ParkingSessionRepository repository;

    public ParkingService(ParkingSessionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ParkingSession> getActiveSessions() {
        return repository.findAllByExitTimeIsNullOrderBySpaceNumberAsc();
    }

    @Transactional
    public ParkingSession park(String registerNumber, Integer spaceNumber) {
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
        return repository.save(new ParkingSession(register, spaceNumber, entryTime));
    }

    @Transactional
    public ParkingSession exit(String registerNumber) {
        String register = normalizeRegister(registerNumber);
        ParkingSession session = repository.findFirstByRegisterNumberIgnoreCaseAndExitTimeIsNull(register)
                .orElseThrow(() -> new ParkingException(HttpStatus.NOT_FOUND, "No parked car has that register."));

        Instant exitTime = Instant.now();
        Duration duration = Duration.between(session.getEntryTime(), exitTime);
        long amountCents = ParkingPricing.calculateCents(duration);
        session.complete(exitTime, amountCents);
        return repository.save(session);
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