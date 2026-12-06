package com.example.parking.api.data;

import java.util.List;

public record ParkingStatus(int capacity, int occupiedSpaces, boolean full, List<ParkingSpace> spaces) {
}
