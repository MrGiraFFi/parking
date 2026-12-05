package com.example.parking.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "parking_session")
public class ParkingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String registrationNumber;

    private int spaceNumber;

    private Instant entryTime;

    private Instant exitTime;

    private Long amountCents;

    protected ParkingSession() {
    }

    public ParkingSession(String registrationNumber, int spaceNumber, Instant entryTime) {
        this.registrationNumber = registrationNumber;
        this.spaceNumber = spaceNumber;
        this.entryTime = entryTime;
    }

    public Long getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getSpaceNumber() {
        return spaceNumber;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public Long getAmountCents() {
        return amountCents;
    }

    public void complete(Instant exitTime, long amountCents) {
        this.exitTime = exitTime;
        this.amountCents = amountCents;
    }
}