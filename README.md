# Parking garage

A small Spring Boot parking-garage simulator. Run it with `mvnw spring-boot:run` (or `mvnw.cmd spring-boot:run` on
Windows), then open `http://localhost:8080`.

The garage has five spaces. Park a car by entering its registration number and choosing an available space; enter the
same registration number at checkout to free the space and see the fee. Sessions are stored in the local H2 database at
`./data/parking`.

Parking costs €0.50 per started 10-minute interval for the first three hours, then €0.30 per started 10-minute interval.

### HTTP API

- `GET /api/parking/status` — capacity, occupied spaces, and availability.
- `POST /api/parking/entry` — JSON body: `{"registrationNumber":"ABC-123","spaceNumber":1}`.
- `POST /api/parking/exit` — JSON body: `{"registrationNumber":"ABC-123"}`; returns duration and fee.
