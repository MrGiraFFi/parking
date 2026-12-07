package com.example.parking.api;

import com.example.parking.api.data.EntryRequest;
import com.example.parking.api.data.ExitReceipt;
import com.example.parking.api.data.ExitRequest;
import com.example.parking.api.data.ParkingSpace;
import com.example.parking.api.data.ParkingStatus;
import com.example.parking.api.data.ParkingTicket;
import com.example.parking.domain.ParkingSession;
import com.example.parking.service.ParkingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static com.example.parking.service.ParkingService.CAPACITY;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {
    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping("/status")
    public ParkingStatus status() {
        List<ParkingSession> activeSessions = parkingService.getActiveSessions();

        List<ParkingSpace> spaces = new ArrayList<>();
        IntStream.rangeClosed(1, CAPACITY).forEach(i -> {
            ParkingSession occupied = activeSessions.stream().filter(session -> session.getSpaceNumber() == i).findFirst().orElse(null);
            ParkingSpace space = new ParkingSpace(i, occupied != null, occupied == null ? null : occupied.getRegisterNumber());
            spaces.add(space);
        });
        return new ParkingStatus(CAPACITY, activeSessions.size(), activeSessions.size() >= CAPACITY, spaces);
    }

    @PostMapping("/entry")
    public ParkingTicket entry(@RequestBody EntryRequest request) {
        ParkingSession parkingSession = parkingService.park(request.registerNumber(), request.spaceNumber());
        return new ParkingTicket(parkingSession.getRegisterNumber(), parkingSession.getSpaceNumber(), parkingSession.getEntryTime());
    }

    @PostMapping("/exit")
    public ExitReceipt exit(@RequestBody ExitRequest request) {
        ParkingSession parkingSession = parkingService.exit(request.registerNumber());
        Duration duration = Duration.between(parkingSession.getEntryTime(), parkingSession.getExitTime());
        long durationMinutes = duration.isNegative() || duration.isZero() ? 0 : (duration.getSeconds() + (duration.getNano() == 0 ? 59 : 60)) / 60;
        return new ExitReceipt(parkingSession.getRegisterNumber(),
                parkingSession.getSpaceNumber(),
                parkingSession.getEntryTime(),
                parkingSession.getExitTime(),
                durationMinutes,
                parkingSession.getAmountCents(),
                BigDecimal.valueOf(parkingSession.getAmountCents(), 2).toPlainString(),
                "EUR");
    }
}
