# Wiremit Web

React customer and admin workspace for the Wiremit transfers API.

## Development

Use Node.js 22.12 or later (Vite 8 requirement), then from this directory run:

```bash
npm install
npm run dev
```

The Vite development server proxies API calls to `http://localhost:8080`. Start the
Spring Boot backend from `../../Backend` first. Sign in with the customer or admin
API credentials configured in `Backend/.env`.

For a separately hosted API, set `VITE_API_BASE_URL` to its origin when building the
frontend. The API must be reachable by the browser and allow cross-origin requests
from the frontend origin, or be routed through a same-origin reverse proxy.

Run `npm run lint` and `npm run build` to validate the frontend.
