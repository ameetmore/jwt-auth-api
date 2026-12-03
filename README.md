# JWT Auth API

A JWT-based authentication and authorization REST API built with Spring Boot 3 and Spring Security, backed by PostgreSQL.

## Features
- User registration & login (BCrypt password hashing)
- JWT generation and validation via a request filter (`Authorization: Bearer <token>`)
- Role-based access control (`USER` / `ADMIN`) using `@PreAuthorize`
- Stateless sessions; proper 400 / 401 / 403 / 409 error responses

## Tech Stack
Java 17, Spring Boot 3.2.5, Spring Security, JJWT 0.11.5, PostgreSQL (H2 for tests)

## Endpoints
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | public | Register a new user (returns JWT) |
| POST | `/api/auth/login` | public | Login and receive JWT |
| GET | `/api/auth/hello` | any valid token | Protected endpoint |
| GET | `/api/auth/admin` | `ADMIN` role | Admin-only endpoint |

## Configuration
| Variable | Description |
|----------|-------------|
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | HMAC signing secret, **at least 32 characters** (required) |
| `JWT_EXPIRY_MS` | Token lifetime in ms (default 86400000) |

Tokens stay valid across restarts as long as `JWT_SECRET` is unchanged.

## Run
Docker Compose (copy `.env.example` to `.env` and set values first; build the jar with `mvn clean package` beforehand because the Dockerfile copies `target/*.jar`):
```bash
docker compose up --build
```
Or locally with Maven (needs a reachable PostgreSQL and the variables above):
```bash
mvn spring-boot:run
```

## Test
```bash
mvn test
```

New users always get the `USER` role; promote to `ADMIN` directly in the database.

[![Spring Boot CI Pipeline](https://github.com/ameetmore/jwt-auth-api/actions/workflows/ci.yml/badge.svg)](https://github.com/ameetmore/jwt-auth-api/actions/workflows/ci.yml)
