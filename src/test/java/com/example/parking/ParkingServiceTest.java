package com.example.parking;

import com.example.parking.api.ParkingException;
import com.example.parking.api.data.ExitReceipt;
import com.example.parking.api.data.ParkingStatus;
import com.example.parking.domain.ParkingSessionRepository;
import com.example.parking.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//TODO should not be necessary to start application for these tests. SpringTest?
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:parking-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ParkingServiceTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingSessionRepository repository;

    @BeforeEach
    void clearSessions() {
        repository.deleteAll();
    }

    @Test
    void tracksOccupancyAndRejectsAnOccupiedSpace() {
        parkingService.park("abc-123", 1);

        assertThrows(ParkingException.class, () -> parkingService.park("xyz-987", 1));
        ParkingStatus status = parkingService.status();
        assertEquals(1, status.occupiedSpaces());
        assertFalse(status.full());
        assertEquals("ABC-123", status.spaces().getFirst().registerNumber());
    }

    @Test
    void rejectsEntryOnceAllFiveSpacesAreOccupied() {
        for (int space = 1; space <= ParkingService.CAPACITY; space++) {
            parkingService.park("CAR-" + space, space);
        }

        assertTrue(parkingService.status().full());
        assertThrows(ParkingException.class, () -> parkingService.park("CAR-6", 1));
    }

    @Test
    void exitReturnsFeeAndFreesTheSpace() {
        parkingService.park("out-123", 3);

        ExitReceipt receipt = parkingService.exit("OUT-123");

        assertEquals("OUT-123", receipt.registerNumber());
        assertTrue(receipt.amountCents() >= 0);
        assertEquals(0, parkingService.status().occupiedSpaces());
    }
}