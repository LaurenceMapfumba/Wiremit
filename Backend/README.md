# Wiremit backend

The Spring Boot REST API is the primary focus of this project and the main
showcase of my Java and backend engineering skills. It demonstrates API design,
validation, transfer business rules, PostgreSQL persistence, authentication,
and data protection. The React application in `Frontend/wiremit/` is a
supporting client for trying the API.

## Requirements

- Java 17 or newer
- Maven 3.6.3 or newer
- PostgreSQL 16 or newer (tested with PostgreSQL 16)
- OpenSSL for generating a local data-encryption key
- Docker, only if building or running the container image

## Local setup

From this directory, copy the example environment file:

```bash
cp .env.example .env
```

Set the database and API passwords in `.env`, then generate a 32-byte
encryption key into that file:

```bash
sed -i "s|^DATA_ENCRYPTION_KEY=.*|DATA_ENCRYPTION_KEY=$(openssl rand -base64 32)|" .env
```

`DATABASE_URL` defaults to `jdbc:postgresql://localhost:5432/wiremit`.
Create the PostgreSQL role and database if they do not already exist:

```sql
CREATE USER wiremit WITH PASSWORD 'choose-a-local-password';
CREATE DATABASE wiremit OWNER wiremit;
```

Set `DATABASE_USERNAME` and `DATABASE_PASSWORD` to match the PostgreSQL role.
For an existing database, retain its current credentials and data. Do not
replace a key used to encrypt existing data: the same
`DATA_ENCRYPTION_KEY` must be retained for the lifetime of that data. Keep
`.env` out of Git and back up the key securely.

Start the API:

```bash
mvn spring-boot:run
```

Run the backend tests and package verification with:

```bash
mvn verify
```

The API listens on port 8080. Open
[`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html)
to explore the API documentation.

## Sensitive data and credentials

Customer and recipient display names and recipient destination references are
encrypted in PostgreSQL with AES-256-GCM. A keyed HMAC is used for destination
reference uniqueness checks. Existing plaintext values are migrated
automatically on startup. If the encryption key is lost or changed without a
proper key migration, encrypted values cannot be read.

API passwords are BCrypt-hashed in memory at application startup; they are not
stored as plaintext in PostgreSQL. Use a secret manager or protected deployment
secrets in production. Customer usernames, transfer amounts, statuses, and
timestamps remain queryable and are not encrypted by this field-level
encryption.

## Transfer API

The root-level transfer endpoints are admin-only because they accept an explicit
customer ID. `GET /health` is public and checks PostgreSQL connectivity.

- `POST /transfers` — create a pending transfer (`customerId`, `recipientId`, `amount`)
- `GET /transfers/{id}` — get one transfer
- `PATCH /transfers/{id}/cancel` — cancel a pending transfer
- `GET /customers/{id}/transfers?status=PENDING` — list newest-first, optionally filtered

Transfer amounts must be from 10.00 through 1000.00 USD with at most two decimal places.
Invalid request values return HTTP 400; cancellation of a non-pending transfer returns
HTTP 409.

## Docker / CI

Build the image from this directory. The multi-stage build runs Maven `verify`
before copying the executable jar and schema into a small JRE runtime image:

```bash
docker build -t wiremit-transfers:local .
```

For local use, start PostgreSQL on a Docker network reachable by the API, then run:

```bash
docker run --rm --name wiremit-transfers \
  --env-file .env \
  -p 8080:8080 \
  wiremit-transfers:local
```

Set `DATABASE_URL` in `.env` to a hostname reachable by the container (for
example, the PostgreSQL service/container name on a shared Docker network);
`localhost` inside the API container refers to that container, not the host. In
CI/CD, provide database, API, and encryption secrets as protected environment
secrets instead of copying `.env` into the image. The container runs as an
unprivileged user and its health check calls `GET /health`.
