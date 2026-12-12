# URL Shortener

Paste a long URL, get a short one, and open it from the UI.

**Stack:** React (Vite) · Spring Boot 3 (Java 21) · PostgreSQL 16 · Docker Compose

## How it works

1. `POST /api/shorten` receives the long URL and validates it (http/https only, max 2048 chars).
2. The URL is saved in Postgres. The database sequence gives it a unique numeric `id`
   (the sequence starts at 100,000,000 so codes are at least 5 characters).
3. The `id` is converted to Base62 (`0-9A-Za-z`), for example `100000000` becomes `6laZE`.
4. That string is the short code. Short URL = `BASE_URL/<code>`.
5. `GET /<code>` decodes Base62 back to the `id`, finds the row by primary key, and replies
   with `302 Found` + `Location: <long url>`.

The short code is never stored. It is always computed from the id, so lookups are a primary-key read.
The same long URL always returns the same short code (deduplicated using a unique SHA-256 hash column).

## Project layout

```
url-shortener/
├── docker-compose.yml
├── backend/                  Spring Boot API
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/example/shortener/
│       ├── Base62.java           encode/decode
│       ├── UrlMapping.java       JPA entity + id sequence
│       ├── UrlRepository.java
│       ├── UrlService.java       validation, dedupe, shorten/resolve
│       └── UrlController.java    POST /api/shorten, GET /{code}
└── frontend/                 React app (Vite) served by nginx
    ├── Dockerfile
    ├── nginx.conf                proxies /api and /{code} to the backend
    └── src/App.jsx, styles.css
```

## Run with Docker (recommended)

Requires Docker with Compose.

```bash
docker compose up --build
```

Open http://localhost:3000, paste a URL, click **Shorten link**, then **Open link** or **Copy link**.

Stop: `docker compose down` (add `-v` to also delete the database volume).

Everything goes through port 3000: nginx serves the React app and forwards
`/api/*` and short codes to the backend. The backend is also reachable directly on http://localhost:8081; Postgres is not exposed to your machine.
To inspect the database: `docker compose exec db psql -U postgres -d shortener -c "select * from urls;"`

## Run locally without Docker (development)

1. Start Postgres with a `shortener` database (user/password `postgres`/`postgres` by default):
   ```bash
   docker run -d --name pg -e POSTGRES_DB=shortener -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16-alpine
   ```
2. Backend (needs JDK 21 and Maven):
   ```bash
   cd backend && mvn spring-boot:run
   ```
   Runs on http://localhost:8081. In this mode short links look like `http://localhost:8081/<code>`.
3. Frontend (needs Node 20+):
   ```bash
   cd frontend && npm install && npm run dev
   ```
   Runs on http://localhost:3000 and proxies to the backend.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/shortener` | JDBC URL |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `postgres` | DB credentials |
| `BASE_URL` | `http://localhost:8081` | Public address placed in short links (set to your domain in production) |

## API

```bash
curl -X POST http://localhost:3000/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://en.wikipedia.org/wiki/Base62"}'
# {"code":"6laZE","shortUrl":"http://localhost:3000/6laZE","longUrl":"https://en.wikipedia.org/wiki/Base62"}

curl -i http://localhost:3000/6laZE     # 302 with Location header
```

Errors return `400` with `{"message": "..."}`. Unknown codes return `404`.

## Run the unit tests

```bash
cd backend && mvn test
```

## Before using this in production

- Replace `ddl-auto: update` with Flyway or Liquibase migrations.
- Change the database password and keep it out of `docker-compose.yml` (use an `.env` file or secrets).
- Add rate limiting and a blocklist/safe-browsing check, since open shorteners get abused for phishing.
- Put HTTPS in front (Caddy, Traefik, or a cloud load balancer) and set `BASE_URL` to `https://your.domain`.
- Optional extras: click counts, expiry dates, custom aliases, a Redis cache for hot links.
- Codes are sequential, so they can be enumerated. If that matters, shuffle the Base62 alphabet or
  scramble the id (for example with a Feistel permutation) before encoding.
