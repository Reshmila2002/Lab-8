# Lab 08 submission screenshots

Create the requests manually in Postman, as required by the lab. Capture each successful response while it is still visible. Include the HTTP method, URL, status and relevant JSON in every Postman image. Mask the password field and most of the JWT in screenshots you share. Keep the actual values in your local Postman requests.

## Task 1 — Project setup and source

1. Capture Spring Initializr with the lab metadata and dependencies if you open it to reproduce the setup. The supplied Maven project already has those settings and the manual JJWT dependencies.
2. Capture the IDE or VS Code project tree with the Java packages and `pom.xml`. Capture the dependency section and `application.properties` with the MongoDB and JWT settings visible. Use the placeholders in the supplied file for the screenshot.

## Task 2 — Run and inspect MongoDB

3. Capture the terminal showing a successful `mvn spring-boot:run` and Spring Boot startup on port 8080.
4. Capture Compass showing the connected server, the `ticket_reservation_db` database and its `users`, `events` and `reservations` collections. Refresh Compass after starting the app. You can also take this screenshot after the first booking.
5. Open a seeded user such as `organizer` in Compass and capture the username, role and enough of the `password` field to show its BCrypt prefix (for example, `$2a$10$`).

## Task 3 — Postman walkthrough

Use `http://localhost:8080` as the base URL.

| Screenshot | Request | Token | What to capture |
| --- | --- | --- | --- |
| 6 | `POST /api/auth/register` | None | `201 Created`, your student number as `username`, role `CUSTOMER` |
| 7 | `POST /api/auth/login` | None | `200 OK`, `tokenType: Bearer`, `expiresInMs: 3600000`, role `CUSTOMER`. Save this token locally |
| 8 | `POST /api/auth/login` as `organizer` | None | `200 OK`, role `ORGANIZER`. Save this token separately |
| 9 | `POST /api/events` | Organizer | `201 Created`, event ID and `availableSeats: 20`. Save the returned event `id` |
| 10 | `POST /api/reservations` | Customer | `201 Created`, two seats, `status: CONFIRMED`, reservation `id` and `reservationCode`. Save the reservation `id` |
| 11 | `GET /api/events/{eventId}` | Customer | `200 OK`, `availableSeats: 18` |
| 12 | `GET /api/reservations/my` | Customer | `200 OK`, the confirmed reservation and `TKT-XXXXXXXX` code |
| 13 | `DELETE /api/reservations/{reservationId}` | Customer | `200 OK`, the same reservation with `status: CANCELLED` |
| 14 | `GET /api/events/{eventId}` | Customer | `200 OK`, `availableSeats: 20` again |

### Request bodies

Replace `XX/2022/XXX` in both fields with your actual student number. Use the real value in Postman only.

**Register**

```json
{
  "username": "XX/2022/XXX",
  "password": "XX/2022/XXX",
  "fullName": "Test User",
  "role": "CUSTOMER"
}
```

**Customer login**

```json
{"username":"XX/2022/XXX","password":"XX/2022/XXX"}
```

**Organizer login**

```json
{"username":"organizer","password":"organizer123"}
```

**Create the event**

```json
{
  "name": "Your Name Concert",
  "description": "Lab 08 event",
  "venue": "Colombo",
  "eventDate": "2030-12-31T18:00:00",
  "totalSeats": 20,
  "ticketPrice": 1000
}
```

**Reserve two seats**

```json
{"eventId":"<event id returned by the create event request>","seats":2}
```

### Additional evidence for the API specification

If you want to show the role rules as well, capture `GET /api/auth/me` with the customer token (`200`), `GET /api/admin/users` with the customer token (`403`) and with the admin token (`200`), and `GET /api/admin/stats` with the admin token (`200`). Capture admin stats before cancellation to show confirmed tickets and revenue.

## Assemble the PDF

Use a cover page with your name, student ID, date, course code, course name and Lab 08 title. Place the screenshots in task order and caption each with the action and the result. Include the project source in a readable code appendix with file names. Add the GitHub repository link after you push the code. The lab sheet lists 26 November 2026 as the deadline.
