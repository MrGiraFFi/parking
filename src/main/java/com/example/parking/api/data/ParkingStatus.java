package com.example.parking.api.data;

import java.util.List;

public record ParkingStatus(int capacity, int occupied, boolean full, List<ParkingSpace> spaces) {
}
