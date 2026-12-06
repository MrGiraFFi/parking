package com.example.parking.api;

import com.example.parking.api.data.EntryRequest;
import com.example.parking.api.data.ExitReceipt;
import com.example.parking.api.data.ExitRequest;
import com.example.parking.api.data.ParkingStatus;
import com.example.parking.api.data.ParkingTicket;
import com.example.parking.service.ParkingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        return parkingService.park(request.registerNumber(), request.spaceNumber());
    }

    @PostMapping("/exit")
    public ExitReceipt exit(@RequestBody ExitRequest request) {
        return parkingService.exit(request.registerNumber());
    }
}