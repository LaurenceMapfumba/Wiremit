# Wiremit

Wiremit is a money-transfer application with a Spring Boot REST API and a small
React frontend for exercising the API.

## Project focus

My main focus on this project was the backend API, because backend development
is where I am strongest and where I feel most confident demonstrating my
skillset. The project gave me an opportunity to apply Java and Spring Boot to
REST API design, request validation, business rules, persistence, authentication,
and PostgreSQL integration. The React frontend is a supporting interface for
trying the customer and admin workflows; the backend is the primary showcase.

## Requirements

- Java 17 or newer
- Maven 3.6.3 or newer
- PostgreSQL 16 or newer (the project has been tested with PostgreSQL 16)
- Node.js 22.12 or newer and npm (to run the frontend; Vite 8 requires a
  compatible modern Node.js runtime)
- OpenSSL (to generate the local data-encryption key)
- Docker Engine with Docker Compose v2 (optional alternative for running the
  backend and PostgreSQL together)

The backend and database can be run without the frontend. Docker is optional;
it is only needed if you want to build and run the backend container.

## Run locally

### 1. Configure PostgreSQL

Create a PostgreSQL role and database, or use an existing database:

```sql
CREATE USER wiremit WITH PASSWORD 'choose-a-local-password';
CREATE DATABASE wiremit OWNER wiremit;
```

Use the same database username and password in the backend environment file.
If the role or database already exists, keep using those rather than creating
duplicates.

### 2. Configure and run the backend

```bash
cd Backend
cp .env.example .env
```

Edit `.env` and set `DATABASE_USERNAME`, `DATABASE_PASSWORD`,
`WIREMIT_PASSWORD`, and `WIREMIT_ADMIN_PASSWORD`. Generate a 32-byte
`DATA_ENCRYPTION_KEY` and save it in `.env`:

```bash
sed -i "s|^DATA_ENCRYPTION_KEY=.*|DATA_ENCRYPTION_KEY=$(openssl rand -base64 32)|" .env
```

Keep the encryption key backed up securely and unchanged for this database.
The `.env` file is Git-ignored and must not be committed.

Start the API from the `Backend/` directory:

```bash
mvn spring-boot:run
```

The backend initializes the schema, migrates existing customer and recipient
names and destination references to encrypted storage, and creates demo data
when the database is empty. The API listens on `http://localhost:8080`.
Interactive API documentation is available at
[`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html).

Alternatively, run PostgreSQL and the backend together with Docker Compose from
the `Backend/` directory:

```bash
cd Backend
cp .env.example .env
# Set the passwords and generate DATA_ENCRYPTION_KEY as described above.
docker compose up --build -d
```

### 3. Run the frontend (optional)

In another terminal:

```bash
cd Frontend/wiremit
npm install
npm run dev
```

Open the Vite URL printed in the terminal. The development server proxies API
requests to `http://localhost:8080`. Sign in with the customer or admin API
credentials configured in `Backend/.env`.

See [`Backend/README.md`](./Backend/README.md) for backend details, API behavior,
security notes, and Docker instructions.
