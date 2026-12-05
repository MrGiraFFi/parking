package com.example.parking.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {

    List<ParkingSession> findAllByExitTimeIsNullOrderBySpaceNumberAsc();

    Optional<ParkingSession> findFirstByRegistrationNumberIgnoreCaseAndExitTimeIsNull(String registrationNumber);

    Optional<ParkingSession> findFirstBySpaceNumberAndExitTimeIsNull(int spaceNumber);
}