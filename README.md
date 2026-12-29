# Event Booking REST API

A Spring Boot REST API and simple web client for a student event platform. Students can find, book and rate events, and suggest new ones. Admins approve events and manage users.

Built for my MSc Computer Science at Nottingham Trent University (2026).

## Features

- Register and log in, with BCrypt password hashing and a JWT issued at login
- Create, update, search and delete events (search by type, venue or date)
- Event suggestions that an admin approves or rejects
- Bookings with checks for full events, past events and double bookings
- Ratings and reviews after an event has finished
- Weather and location details added from OpenWeatherMap and GeoNames
- Nearby events from the Skiddle API

## Built with

Java 17, Spring Boot 3.4, Spring Data MongoDB, Spring Security, JJWT, MongoDB Atlas, Maven, Docker, HTML and JavaScript. Load-tested with Apache JMeter.

## Structure

| Package | Purpose |
|---|---|
| `controller` | REST endpoints |
| `service` | Business rules and calls to external APIs |
| `repository` | MongoDB access |
| `model`, `dto` | Stored data and request or response objects |
| `config`, `util` | Security, CORS and JWT |

## Run it

1. Copy `.env.example` to `.env` and add your own values.
2. Build and start:

```bash
./mvnw clean package -DskipTests
docker compose up --build
```

3. Open http://localhost:8081

## Main endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Log in and get a JWT |
| GET | `/api/events` | List approved events |
| POST | `/api/events/submit` | Suggest an event |
| PUT | `/api/events/{id}/approve` | Approve an event |
| POST | `/api/events/{id}/register` | Book an event |
| POST | `/api/events/{id}/rate` | Rate an event |

## Known limits and next steps

- The JWT is issued at login but is not checked on each request yet, so the admin endpoints are open. Next step: add a JWT filter and role checks. Do not deploy it publicly before that.
- Add unit tests for the booking and rating rules.
