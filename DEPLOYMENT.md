# MiniShop deployment

## Requirements

- Java 26
- PostgreSQL 15 or later, with an empty database for a new installation
- A reverse proxy or platform ingress that terminates HTTPS

## Configure and build

Set these environment variables in the deployment platform's secret/configuration store:

| Variable | Required | Purpose |
| --- | --- | --- |
| `DB_URL` | No | JDBC URL; defaults to `jdbc:postgresql://localhost:5432/minishop` |
| `DB_USERNAME` | Yes | PostgreSQL application account |
| `DB_PASSWORD` | Yes | PostgreSQL application password |
| `PORT` | No | HTTP port; defaults to `8080` |
| `SESSION_COOKIE_SECURE` | No | Keep `true` in HTTPS deployments; set `false` only for local HTTP development |
| `DB_POOL_SIZE` | No | Hikari connection pool size; defaults to `10` |
| `PEXELS_API_KEY` | No | Enables administrator product image search |

Create the database and apply `db/schema-postgresql.sql` once using a database migration account. Run the application with a separate account that has only the required table read/write permissions. Hibernate schema handling defaults to `validate`; it will fail at startup if the schema is missing or out of date. Apply future schema changes through reviewed database migrations before deploying the matching application version.

Build the executable jar with:

```sh
./mvnw -DskipTests package
```

On Windows, use `mvnw.cmd` in place of `./mvnw`. Start the app with:

```sh
java -jar target/minishop-0.0.1-SNAPSHOT.jar
```

Configure the ingress to forward to the chosen `PORT` and serve the application only over HTTPS. The session cookie is HTTP-only, Secure by default, and SameSite Strict.

## Create the first administrator

Register a normal account through `/register`, then promote that account using a controlled database session:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = lower('admin@example.com');
```

Confirm exactly one intended account was updated. Do not add an unauthenticated public administrator registration flow.
Administrators sign in at `/admin-login.html`; customers use `/login.html`.

## Before launch

- Use a new database password. A previous local configuration contained a database credential; rotate that credential anywhere it was reused.
- Confirm HTTPS, database backups, and restore procedures in the hosting environment.
- Image search is optional and requires `PEXELS_API_KEY`. Checkout currently supports cash on delivery only; no card/UPI payment provider is integrated.
- Set platform health checks to the application root (`/`) and monitor application logs and PostgreSQL connection limits.
