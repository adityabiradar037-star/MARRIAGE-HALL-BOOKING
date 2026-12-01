# Marriage Hall Booking System

Spring Boot REST API with a Bootstrap + JavaScript frontend and MySQL persistence.

## Requirements
- JDK 17 or later
- Maven 3.8+
- MySQL 8.x

## Database setup
1. Start MySQL.
2. Open MySQL Workbench or the MySQL command line.
3. Run `src/main/resources/schema.sql`.
4. Check `src/main/resources/application.properties`. Defaults are username `root` and password `password`.

You can override database settings with environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

## Run in Eclipse
1. Extract the ZIP.
2. Eclipse: **File → Import → Existing Maven Projects**.
3. Select the extracted `marriage hall` folder and finish.
4. Wait for Maven dependencies to download.
5. Confirm MySQL is running and the credentials are correct.
6. Run `MarriageHallApplication.java` as **Java Application** or **Spring Boot App**.

Or run from the project folder:
```bash
mvn spring-boot:run
```

Open the frontend: http://localhost:8080/

## REST endpoints
Base URL: `http://localhost:8080/api/v1/hall-bookings`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/hall-bookings` | Create booking (201) |
| GET | `/api/v1/hall-bookings` | List bookings (200) |
| GET | `/api/v1/hall-bookings/{id}` | Get one booking (200) |
| PUT | `/api/v1/hall-bookings/{id}` | Update booking (200) |
| DELETE | `/api/v1/hall-bookings/{id}` | Delete booking (204) |
| GET | `/api/v1/hall-bookings/reports/dates?start=2027-01-01&end=2027-12-31` | Filter by date range |
| GET | `/api/v1/hall-bookings/reports/capacity?minCapacity=100` | Filter by minimum capacity |
| GET | `/api/v1/hall-bookings/reports/status?status=CONFIRMED` | Filter by status |

## Validation and booking rules
- Event date must be in the future.
- Hall capacity must be greater than 50.
- Rent amount must be greater than 0.
- The same hall cannot have two active bookings on the same date.
- A `CANCELLED` booking does not block a new booking for that hall/date.
- Updating a booking excludes that booking's own ID from the conflict check.
- Invalid input returns HTTP 400; a booking conflict returns HTTP 409; missing ID returns HTTP 404.

## Example POST JSON
```json
{
  "customerName": "Anand Kumar",
  "hallName": "Royal Palace Hall",
  "eventDate": "2027-12-25",
  "hallCapacity": 300,
  "rentAmount": 50000.00,
  "bookingStatus": "CONFIRMED"
}
```

The database table is `MarriageHallBookings`; Hibernate also updates the schema at startup (`ddl-auto=update`).
