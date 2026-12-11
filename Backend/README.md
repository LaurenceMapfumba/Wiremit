A simple service for wiremit transfers where customers can send money in USD to recipients they have saved.

## Sensitive data and credentials

Customer and recipient display names and recipient destination references are
encrypted in PostgreSQL with AES-256-GCM. A keyed HMAC is used only for the
destination-reference uniqueness index; it does not expose the reference itself.
Existing plaintext values are migrated automatically on startup. The same
`DATA_ENCRYPTION_KEY` must be retained for the lifetime of the data; losing or
changing it makes encrypted values unreadable.

For a fresh local setup, after copying `.env.example` to `.env`, generate a key
directly into the ignored file (run once only; keep the key for future starts):

```bash
sed -i "s|^DATA_ENCRYPTION_KEY=.*|DATA_ENCRYPTION_KEY=$(openssl rand -base64 32)|" .env
```

Keep it outside Git and use a secret manager or protected deployment secret in
production. Do not store database or API credentials in source control. API
passwords are BCrypt-hashed in memory when the application starts; they are not
saved as plaintext in the database.
Customer usernames, transfer amounts, statuses, and timestamps remain queryable
and are not encrypted by this field-level encryption.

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

Build the image from the `Backend/` directory. The multi-stage build runs Maven `verify`
before copying the executable jar and schema into a small JRE runtime image:

```bash
cd Backend
docker build -t wiremit-transfers:local .
```

For local use, start PostgreSQL on a Docker network reachable by the API, then run:

```bash
docker run --rm --name wiremit-transfers \
  --env-file .env \
  -p 8080:8080 \
  wiremit-transfers:local
```

Set `DATABASE_URL` in `.env` to a hostname reachable from the container (for example
the PostgreSQL service/container name on a shared Docker network); `localhost` inside
the API container refers to that container, not the host. In CI/CD, provide database
and API passwords as protected environment/secrets and pass them as container
environment variables instead of copying `.env` into the image. The container runs as
an unprivileged user and its health check calls `GET /health`.
