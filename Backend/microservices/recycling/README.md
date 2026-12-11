# Recycling Service

Run `RecyclingApplication` with Java 17. The API listens on port 8083.
Recycling uses a locally installed MySQL server; no Docker is required.

## Local WAMP setup

1. Start WAMP's MySQL service from the tray menu. The configured MySQL port is 3306.
2. Recycling defaults to `127.0.0.1:3306`, username `root`, and an empty password.
   If you set a root password in WAMP, provide `RECYCLING_DB_PASSWORD` in the
   IntelliJ run configuration. Use `RECYCLING_DB_USERNAME` for another account.
3. Remove old `RECYCLING_DB_URL` or credential overrides if they still point to
   the old container or its unprovisioned `eco` account.
4. Run Eureka and RabbitMQ locally, then restart Recycling.

The JDBC URL creates `recycling_db` if necessary, and Hibernate updates its schema.
The optional `Backend/local-setup/mysql.sql` script creates a dedicated `eco`
account. To use it, set both username and password overrides explicitly.

Swagger: `http://localhost:8083/swagger-ui.html`.
Gateway API: `http://localhost:8030/api/recycling/centers`.

If startup fails with a Hibernate dialect or SqlExceptionHelper error, look for
the earlier MySQL/Hikari error. Test the configured account in WAMP's MySQL console;
a stopped server or incorrect credentials cannot be fixed by setting a dialect.
