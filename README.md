# Match Odds API

REST API for matches and their odds. Java 17, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Maven.

Assignment: [docs/assignment.pdf](docs/assignment.pdf)

## Run

```bash
docker compose up --build
```

- API: http://localhost:8080/api/matches
- Swagger UI: http://localhost:8080/swagger-ui.html
- Demo page: http://localhost:8080/

To run without Docker, start PostgreSQL (`docker compose up -d db`) and run `./mvnw spring-boot:run`. The connection can be set with `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.

## Tests

```bash
./mvnw test
```

## Endpoints

| Method | Path | Success |
|--------|------|---------|
| GET    | `/api/matches?sport=&from=&to=&team=&page=&size=&sort=` | 200 |
| GET    | `/api/matches/{id}` | 200 |
| POST   | `/api/matches` | 201 |
| PUT    | `/api/matches/{id}` | 200 |
| DELETE | `/api/matches/{id}` | 204 |
| GET    | `/api/matches/{id}/odds` | 200 |
| GET    | `/api/matches/{id}/odds/{oddsId}` | 200 |
| POST   | `/api/matches/{id}/odds` | 201 |
| PUT    | `/api/matches/{id}/odds/{oddsId}` | 200 |
| DELETE | `/api/matches/{id}/odds/{oddsId}` | 204 |

Sample requests: [requests.http](requests.http)
