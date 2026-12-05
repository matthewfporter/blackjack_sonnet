# CLAUDE.md

## Project Overview
Single-user Blackjack game in a monorepo.

- `backend/`: Java 25, Spring Boot 4, Maven, Spring Web, Spring Data JPA, PostgreSQL
- `frontend/`: Angular 22.3.0, standalone components

## Architecture
- The backend owns all deck shuffling, dealing, hit/stand logic and score persistence.
- The frontend displays state returned by the backend and sends player actions. It holds no game logic.
- Keep REST endpoints clean under `/api/game/**`. Score history is `GET /api/game/history`.
- The backend runs on port 8082 and the frontend dev server on port 4201 (the allowed CORS origin).

## Local Database
PostgreSQL, for local development only.

| Setting  | Value             |
|----------|-------------------|
| Host     | `localhost`       |
| Port     | `5432`            |
| Database | `blackjack_sonnet` |
| Username | `blackjack_admin` |
| Password | `postgres`        |

JDBC URL: `jdbc:postgresql://localhost:5432/blackjack_sonnet`

## Backend Commands
Run from `backend/`. These use the Maven wrapper.

```bash
./mvnw clean package    # build and run tests
./mvnw test             # run tests only
./mvnw test -Dtest=ClassName    # run one test class
./mvnw spring-boot:run  # start the app
```

## Frontend Commands
Run from `frontend/`.

```bash
npm install             # install dependencies
npm run build           # build (ng build)
npm test -- --watch=false    # run tests once (ng test)
npm start               # start the dev server (ng serve)
```
