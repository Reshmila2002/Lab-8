# Ticket Reservation System

Lab 08 for COSC 32133 / BECS 32263 Full-Stack Software Development. The REST API uses Java 17, Spring Boot 3.2.12, Spring Security 6, JJWT 0.11.5 and MongoDB.

## Run locally

1. Install Java 17 or 21, Maven, MongoDB Community Server, MongoDB Compass and Postman.
2. Start MongoDB and connect Compass to `mongodb://localhost:27017`. The app uses `ticket_reservation_db`.
3. From this folder, run:

   ```powershell
   mvn spring-boot:run
   ```

4. Wait for the Spring Boot startup message and refresh the database in Compass. The API listens at `http://localhost:8080`.

For Atlas, set the PowerShell environment variable `MONGODB_URI` to your connection string with `ticket_reservation_db` as the database name before starting Maven. Keep the real URI out of Git and screenshots.

A fresh HS384 signing key is generated at startup by default and tokens expire after one hour. To keep tokens valid across restarts, set `JWT_SECRET` to a private value of 48 to 63 UTF-8 bytes. Use the seeded accounts on a local or private lab database. Set `SEED_DEMO_DATA=false` to disable seeding. This lab setup assumes one running application instance. Seat availability is checked and decremented in one MongoDB update. Booking and cancellation also update a separate reservation document, with compensating updates on application-level failures.

| Username | Lab password | Role |
| --- | --- | --- |
| admin | admin123 | ADMIN |
| organizer | organizer123 | ORGANIZER |
| customer | customer123 | CUSTOMER |

## API

Send JSON with `Content-Type: application/json` for requests with bodies. For protected requests, choose **Authorization → Bearer Token** in Postman and paste the token from the appropriate login response.

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | `/api/auth/register` | Public customer registration |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/me` | Signed-in user |
| GET | `/api/events` | Signed-in user. Optional `?search=concert` |
| GET | `/api/events/{id}` | Signed-in user |
| POST | `/api/events` | Admin or organizer |
| PUT | `/api/events/{id}` | Admin or event owner |
| DELETE | `/api/events/{id}` | Admin. Returns 409 when reservation history exists |
| POST | `/api/reservations` | Customer |
| GET | `/api/reservations/my` | Customer |
| GET | `/api/reservations` | Admin sees all. Organizer sees reservations for their events |
| DELETE | `/api/reservations/{id}` | Admin or reservation owner |
| GET | `/api/admin/users` | Admin |
| POST | `/api/admin/users` | Admin. Accepts the registration body with the requested role |
| GET | `/api/admin/stats` | Admin. Ticket and revenue totals use confirmed reservations |

## GitHub and submission

Copy `pom.xml`, `src`, `README.md`, `SCREENSHOTS.md` and the hidden `.gitignore` into the root of your clone, then commit and push in your own clone. The repository shows the source. Run the API locally for the Postman and Compass screenshots.

The [screenshot checklist](SCREENSHOTS.md) contains the sequence and example request bodies.
