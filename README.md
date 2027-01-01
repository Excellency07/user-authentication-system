# User Authentication System

A REST API for user registration, login and account management, built with Spring Boot. It uses short-lived JWT access tokens, single-use refresh tokens, and server-side sessions in Redis, so users can log out of one device or all of them.

## Features

- Registration and login, with passwords hashed using BCrypt
- JWT access tokens signed with an RSA key pair (RS256), valid for 15 minutes
- Refresh tokens that work once and are replaced on every refresh, valid for 1 day
- Logout from the current device, or from all devices
- View, update and delete your own account
- Changing the password or deleting the account ends all sessions
- Input validation and JSON error responses

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4, Spring Security (OAuth2 resource server) |
| Database | PostgreSQL 17, Spring Data JPA, Flyway migrations |
| Sessions and refresh tokens | Redis 7 |
| Build and tools | Maven, Docker Compose, Lombok, MapStruct |

## Getting started

### Requirements

- JDK 21
- Docker with Docker Compose
- OpenSSL, to create the signing keys

Ports `8080` (API), `5432` (PostgreSQL) and `6380` (Redis) must be free.

### 1. Clone the repository

```bash
git clone https://github.com/Excellency07/user-authentication-system.git
cd user-authentication-system
```

### 2. Create the `.env` file

```bash
cp .env.example .env
```

Open `.env` and set your own password.

| Variable | Description |
|---|---|
| `DB_NAME` | PostgreSQL database name |
| `DB_USERNAME` | PostgreSQL user |
| `DB_PASSWORD` | PostgreSQL password |

### 3. Generate the JWT keys

The keys are not in the repository, because anyone with the private key can create valid tokens. Create your own pair:

```bash
mkdir -p src/main/resources/keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out src/main/resources/keys/private.pem
openssl pkey -in src/main/resources/keys/private.pem -pubout -out src/main/resources/keys/public.pem
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

This also starts PostgreSQL and Redis from `compose.yaml`, and Flyway creates the database table. The API runs at `http://localhost:8080`. Check it with:

```bash
curl http://localhost:8080/api/account/public-hello
# Hello
```

## API endpoints

### Authentication: `/api/auth`

| Method | Path | Access token | Description | Success |
|---|---|---|---|---|
| POST | `/api/auth/register` | No | Create an account | 201 |
| POST | `/api/auth/login` | No | Log in and get tokens | 200 |
| POST | `/api/auth/refresh` | No | Exchange a refresh token for new tokens | 200 |
| POST | `/api/auth/logout` | Yes | Log out of the current device | 204 |
| POST | `/api/auth/logout-all` | Yes | Log out of all devices | 204 |

### Account: `/api/account`

| Method | Path | Access token | Description | Success |
|---|---|---|---|---|
| GET | `/api/account/public-hello` | No | Public test endpoint | 200 |
| GET | `/api/account/me` | Yes | Get your account | 200 |
| PATCH | `/api/account/update` | Yes | Change your name | 200 |
| PATCH | `/api/account/reset-password` | Yes | Change your password and end all sessions | 204 |
| DELETE | `/api/account/delete` | Yes | Delete your account | 204 |

Protected endpoints need this header:

```
Authorization: Bearer <access_token>
```

## Testing the endpoints

The examples use `curl`. In Postman, use the same URLs and bodies. For register, login and refresh, set Authorization to **No Auth**: an empty or expired Bearer token causes a 401 even on public endpoints.

### Register

```bash
curl -i -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Jane Doe","email":"jane@example.com","password":"Secret@123"}'
```

The name must be 2 to 100 characters. The password must be 8 to 64 characters, with at least one uppercase letter, one lowercase letter, one number and one of `@$!%*?&`. Other special characters are not accepted.

### Log in

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"jane@example.com","password":"Secret@123"}'
```

```json
{
  "access_token": "eyJraWQiOi...",
  "refresh_token": "kX3v...",
  "token_type": "Bearer",
  "expires_in": 900
}
```

`expires_in` is in seconds. Save the tokens for the next requests:

```bash
ACCESS_TOKEN='paste the access_token here'
REFRESH_TOKEN='paste the refresh_token here'
```

### Get your account

```bash
curl http://localhost:8080/api/account/me \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "role": "USER",
  "createdAt": "2027-01-01T08:22:50.051863Z"
}
```

### Update your name

```bash
curl -X PATCH http://localhost:8080/api/account/update \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Jane Smith"}'
```

### Refresh the tokens

```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"
```

The response has the same format as login. The old refresh token stops working, so save the new one.

### Log out

```bash
# current device
curl -i -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer $ACCESS_TOKEN"

# all devices
curl -i -X POST http://localhost:8080/api/auth/logout-all \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

To see the difference, log in twice to create two sessions. After `logout` with the first token, `/me` returns 401 for the first token and 200 for the second. After `logout-all`, both return 401.

### Change your password

```bash
curl -i -X PATCH http://localhost:8080/api/account/reset-password \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"oldPassword":"Secret@123","newPassword":"NewSecret@456"}'
```

All sessions end, so log in again with the new password.

### Delete your account

```bash
curl -i -X DELETE http://localhost:8080/api/account/delete \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

## Error responses

Most errors use this format:

```json
{
  "timestamp": "2027-01-01T08:22:51.885Z",
  "status": 401,
  "error": "Invalid Refresh Token",
  "description": "Session has been logged out"
}
```

For validation errors, `description` lists the message for each invalid field.

| Status | When |
|---|---|
| 400 | Invalid input, malformed JSON, or wrong old password |
| 401 | Wrong email or password, or an invalid, expired or logged-out token |
| 404 | Account or URL not found |
| 405 | Wrong HTTP method |
| 409 | Email is already registered |

When an access token is missing or rejected, the 401 response has an empty body and the reason is in the `WWW-Authenticate` header.

## How authentication works

1. **Login** creates a session ID (`sid`) and adds it to the account's active sessions in Redis. Both tokens belong to that session.
2. **Every protected request** checks the JWT's signature and expiry, and that its `sid` is still active.
3. **Refresh** deletes the used refresh token and issues a new pair for the same session.
4. **Logout** removes one `sid`. **Logout-all** removes every session of the account. Access and refresh tokens of an ended session stop working immediately.

| Redis key | Value | Lifetime |
|---|---|---|
| `sessions:<accountId>` | Set of active session IDs | 1 day, renewed on login and refresh |
| `refresh-token:<SHA-256 hash>` | `accountId:sid:jti` | 1 day |

Refresh tokens are stored only as hashes.

## Running the tests

The project currently has one test, which checks that the application starts. It needs the database and Redis to be running, and the variables from `.env`:

```bash
docker compose up -d
set -a; source .env; set +a
./mvnw test
```

## Project structure

```
src/main/java/com/backend/account_management_system
├── config        Security and JWT configuration
├── controller    REST endpoints
├── dao           Entities and repositories
├── exception     Custom exceptions and global error handler
├── model         DTOs, enums and mappers
├── security      Loads accounts for Spring Security
└── service       Business logic, tokens and sessions
src/main/resources
├── db/migration  Flyway SQL migrations
└── keys          JWT keys (generated locally, not committed)
```

## Stopping the services

Stopping the application also stops the containers it started. To remove them:

```bash
docker compose down      # keeps the data
docker compose down -v   # also deletes the data
```
