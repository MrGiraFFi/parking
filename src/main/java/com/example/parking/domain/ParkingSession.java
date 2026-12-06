package com.example.parking.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "parking_session")
public class ParkingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String registerNumber;

    private int spaceNumber;

    private Instant entryTime;

    private Instant exitTime;

    private Long amountCents;

    protected ParkingSession() {
    }

    public ParkingSession(String registerNumber, int spaceNumber, Instant entryTime) {
        this.registerNumber = registerNumber;
        this.spaceNumber = spaceNumber;
        this.entryTime = entryTime;
    }

    public Long getId() {
        return id;
    }

    public String getRegisterNumber() {
        return registerNumber;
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