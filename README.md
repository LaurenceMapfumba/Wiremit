A simple service for wiremit transfers where customers can send money in USD to recipients they have saved.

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
