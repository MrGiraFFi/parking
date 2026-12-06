package com.example.parking;

import com.example.parking.api.data.ApiError;
import com.example.parking.api.data.EntryRequest;
import com.example.parking.api.data.ExitReceipt;
import com.example.parking.api.data.ExitRequest;
import com.example.parking.api.data.ParkingStatus;
import com.example.parking.api.data.ParkingTicket;
import com.example.parking.domain.ParkingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:parking-context;DB_CLOSE_DELAY=-1",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureRestTestClient
class ParkingApplicationTests {
    public static final String REGISTER_NUMBER = "ABC-123";

    @Autowired
    RestTestClient restTestClient;

    @Autowired
    private ParkingSessionRepository repository;

    @BeforeEach
    void clearSessions() {
        repository.deleteAll();
    }

    @Test
    void happyCase() {
        restTestClient.get().uri("/api/parking/status")
                .exchange().expectStatus().isOk().expectBody(ParkingStatus.class)
                .value(parkingStatus -> {
                    assertNotNull(parkingStatus);
                    assertEquals(0, parkingStatus.occupiedSpaces());
                });

        EntryRequest entryRequest = new EntryRequest(REGISTER_NUMBER, 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest)
                .exchange().expectStatus().isOk().expectBody(ParkingTicket.class)
                .value(parkingTicket -> {
                    assertNotNull(parkingTicket);
                    assertEquals("ABC-123", parkingTicket.registerNumber());
                    assertEquals(Instant.now().toEpochMilli(), parkingTicket.entryTime().toEpochMilli(), 100);
                });

        restTestClient.get().uri("/api/parking/status")
                .exchange().expectStatus().isOk().expectBody(ParkingStatus.class)
                .value(parkingStatus -> {
                    assertNotNull(parkingStatus);
                    assertEquals(1, parkingStatus.occupiedSpaces());
                    assertEquals(5, parkingStatus.spaces().size());
                });

        ExitRequest exitRequest = new ExitRequest(REGISTER_NUMBER);
        restTestClient.post().uri("/api/parking/exit").body(exitRequest)
                .exchange().expectStatus().isOk().expectBody(ExitReceipt.class)
                .value(exitReceipt -> {
                    assertNotNull(exitReceipt);
                    assertEquals("ABC-123", exitReceipt.registerNumber());
                    assertTrue(exitReceipt.entryTime().isBefore(exitReceipt.exitTime()));
                    assertTrue(exitReceipt.amountCents() > 0);
                    assertEquals(1, exitReceipt.durationMinutes());
                });

        restTestClient.get().uri("/api/parking/status")
                .exchange().expectStatus().isOk().expectBody(ParkingStatus.class)
                .value(parkingStatus -> {
                    assertNotNull(parkingStatus);
                    assertEquals(0, parkingStatus.occupiedSpaces());
                });
    }

    @Test
    void spaceTaken() {
        EntryRequest entryRequest = new EntryRequest(REGISTER_NUMBER, 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest)
                .exchange().expectStatus().isOk();

        EntryRequest entryRequest2 = new EntryRequest("ABC-222", 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest2)
                .exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody(ApiError.class).value(apiError -> assertEquals("Parking space 1 is occupied.", apiError.message()));
    }

    @Test
    void carAlreadyParked() {
        EntryRequest entryRequest = new EntryRequest(REGISTER_NUMBER, 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest)
                .exchange().expectStatus().isOk();

        EntryRequest entryRequest2 = new EntryRequest(REGISTER_NUMBER, 3);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest2)
                .exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody(ApiError.class).value(apiError -> assertEquals("This car is already parked.", apiError.message()));
    }

    @Test
    void exitWithNotFoundCar() {
        ExitRequest exitRequest = new ExitRequest(REGISTER_NUMBER);
        restTestClient.post().uri("/api/parking/exit").body(exitRequest)
                .exchange().expectStatus().isNotFound()
                .expectBody(ApiError.class).value(apiError -> assertEquals("No parked car has that register.", apiError.message()));
    }

    @Test
    void validations() {
        EntryRequest entryRequest = new EntryRequest("", 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest)
                .exchange().expectStatus().isBadRequest()
                .expectBody(ApiError.class).value(apiError -> assertEquals("Enter a register number.", apiError.message()));
        EntryRequest entryRequest2 = new EntryRequest("WayTooLongRegisterNumberToWorkWithThisSystem", 1);
        restTestClient.post().uri("/api/parking/entry").body(entryRequest2)
                .exchange().expectStatus().isBadRequest()
                .expectBody(ApiError.class).value(apiError -> assertEquals("Register number must be 20 characters or fewer.", apiError.message()));
    }
}
