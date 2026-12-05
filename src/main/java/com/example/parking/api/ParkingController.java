package com.example.parking.api;

import com.example.parking.ParkingDtos.*;
import com.example.parking.service.ParkingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping("/status")
    public ParkingStatus status() {
        return parkingService.status();
    }

    @PostMapping("/entry")
    public ParkingTicket entry(@RequestBody EntryRequest request) {
        return parkingService.park(request.registrationNumber(), request.spaceNumber());
    }

    @PostMapping("/exit")
    public ExitReceipt exit(@RequestBody ExitRequest request) {
        return parkingService.exit(request.registrationNumber());
    }
}