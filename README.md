# Wiremit

Wiremit contains a Spring Boot API and a React frontend:

- [`Backend/`](./Backend/) — API, PostgreSQL schema, tests, and Docker build.
- [`Frontend/wiremit/`](./Frontend/wiremit/) — customer and admin web application.

## Run locally

1. Configure `Backend/.env` with PostgreSQL, customer API, and admin API
   credentials, and a generated `DATA_ENCRYPTION_KEY` (see
   [`Backend/README.md`](./Backend/README.md)). The file is Git-ignored; see
   [`Backend/.env.example`](./Backend/.env.example).
2. Start PostgreSQL and launch the backend:

   ```bash
   cd Backend
   mvn spring-boot:run
   ```

3. In another terminal, launch the frontend:

   ```bash
   cd Frontend/wiremit
   npm install
   npm run dev
   ```

4. Open the Vite URL printed in the terminal. The development server proxies API
   requests to `http://localhost:8080`. Sign in with the customer or admin API
   credentials configured in `Backend/.env`.

The backend API and container instructions are in [`Backend/README.md`](./Backend/README.md).
