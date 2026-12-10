# Interview & Meeting Slot Booking System

A full-stack web application for viewing a daily schedule and booking interviews or meetings without double-booking, operating on a single shared schedule in the `Asia/Colombo` time zone.

## Tech Stack
- **Frontend:** React 19, Vite 6, React Router
- **Backend:** Spring Boot 3.4.3 (Java 21, Maven)
- **Database:** MySQL 8.0 (Spring Data JPA / Hibernate)
- **Environment Management:** `.env` via `spring-dotenv` (backend) and Vite `import.meta.env` (frontend)

---

## Project Architecture

```text
interview-meeting-booking-system/
├── .env.example
├── .gitignore
├── README.md
├── postman/
│   └── booking-system.postman_collection.json
├── backend/
│   ├── .env.example
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/gamage/booking/
│       │   ├── BookingApplication.java
│       │   ├── config/       # TimezoneConfig (Asia/Colombo), CorsConfig
│       │   ├── controller/   # BookingController
│       │   ├── route/        # BookingRoutes (/api/bookings)
│       │   ├── service/      # BookingService (atomic overlap validation + locking)
│       │   ├── repository/   # BookingRepository (ordered query + PESSIMISTIC_WRITE)
│       │   ├── model/        # Booking, BookingType (Interview | Meeting)
│       │   ├── dto/          # CreateBookingRequest, BookingResponse, ApiErrorResponse
│       │   └── exception/    # GlobalExceptionHandler, BookingConflictException, InvalidBookingException
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── schema.sql
│       └── test/java/com/gamage/booking/
│           ├── controller/   # BookingControllerIntegrationTest
│           └── service/      # BookingServiceConcurrencyTest
└── frontend/
    ├── .env.example
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── routes/           # AppRoutes
        ├── pages/            # DailySchedulePage
        ├── components/       # ScheduleList, BookingForm
        ├── services/         # bookingService
        ├── utils/            # dateTime (Asia/Colombo helpers)
        └── styles/           # app.css
```

---

## Local Setup & Run Commands

### 1. Prerequisites
- **Java 21** and **Apache Maven 3.9+**
- **Node.js 20+** and **npm**
- **MySQL 8.0**

### 2. Initialize the MySQL Database
Run `backend/src/main/resources/schema.sql` in MySQL Workbench or via CLI:
```powershell
Get-Content backend\src\main\resources\schema.sql -Raw | mysql -u root -p
```
This creates the `booking_system` database and `bookings` table with an index on `(booking_date, start_time)` and a `CHECK (end_time > start_time)` constraint.

### 3. Configure Environment Variables (`.env`)
Copy the example files and set your local database credentials:
```powershell
Copy-Item backend\.env.example backend\.env
Copy-Item frontend\.env.example frontend\.env
```
Update `DB_USERNAME` and `DB_PASSWORD` in `backend/.env`.

### 4. Run the Backend (Spring Boot)
```powershell
cd backend
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`.

### 5. Run the Frontend (React + Vite)
In a separate terminal:
```powershell
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.

---

## API Reference & Postman Collection

Import [`postman/booking-system.postman_collection.json`](postman/booking-system.postman_collection.json) into Postman to test all endpoints.

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/bookings?date=YYYY-MM-DD` | Returns bookings for the date ordered by `startTime ASC` (defaults to today in `Asia/Colombo` if `date` is omitted). |
| `POST` | `/api/bookings` | Validates and atomically creates a booking (`201 Created`), or returns `400 Bad Request` / `409 Conflict`. |

---

## Test Evidence

### Automated Test Suite
Run all backend integration and concurrency tests:
```powershell
mvn -f backend/pom.xml test
```
Observed result:
```text
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Verified Scenarios & Screenshots

1. **Successful Booking (`201 Created`)**
   - Request: `POST /api/bookings` with `{"title": "Backend Engineer Interview", "type": "Interview", "date": "2026-12-14", "startTime": "10:00", "endTime": "10:30"}`
   - Result: Returns `201 Created`; `GET /api/bookings?date=2026-12-14` returns bookings sorted by `startTime ASC`.
   - Verified by: `BookingControllerIntegrationTest.successfulBookingAndScheduleOrder`

   ![Successful Booking](test-evidence/successful-booking.png)

2. **Overlapping Booking Rejected (`409 Conflict`)**
   - Existing slot: `10:00–10:30` on `2026-12-14`
   - Request: `POST /api/bookings` with `startTime: "10:15"`, `endTime: "10:45"`
   - Result: Returns `409 Conflict` with `"Time slot 10:15-10:45 overlaps with existing Interview 'Frontend Interview' (10:00-10:30) on 2026-12-14."`
   - Verified by: `BookingControllerIntegrationTest.overlappingBookingIsRejected`

   ![Overlap Rejected](test-evidence/overlap-rejected.png)

3. **Back-to-Back Booking Allowed (`201 Created`)**
   - Existing slot: `10:00–10:30` on `2026-12-14`
   - Request: `POST /api/bookings` with `startTime: "10:30"`, `endTime: "11:00"`
   - Result: Returns `201 Created`; both bookings appear in order on the daily schedule.
   - Verified by: `BookingControllerIntegrationTest.backToBackBookingIsAllowed`

   ![Back-to-Back Booking](test-evidence/back-to-back-success.png)

4. **Invalid Time Range Rejected (`400 Bad Request`)**
   - Request: `POST /api/bookings` with `startTime: "11:30"`, `endTime: "11:00"` (and equal start/end `11:00–11:00`)
   - Result: Returns `400 Bad Request` with `"End time must be later than start time on the same date."`
   - Verified by: `BookingControllerIntegrationTest.invalidTimeRangeIsRejected`

   ![Invalid Time Range](test-evidence/invalid-range.png)

5. **Atomic Simultaneous Request Protection**
   - 10 concurrent threads simultaneously submit identical bookings (`15:00–15:30` on `2026-12-14`).
   - Result: Exactly **1** booking succeeds and **9** are rejected with `BookingConflictException`.
   - Verified by: `BookingServiceConcurrencyTest.simultaneousRequestsCannotDoubleBook`
