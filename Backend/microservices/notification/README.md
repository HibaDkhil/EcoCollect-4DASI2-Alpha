# Notification Service (Python / Flask)

Port: **8087**. Eureka application: **NOTIFICATION**. No login or token is required.
The default database is the existing local SQLite file in `instance/`.

## Run in WSL

Start Eureka on Windows in IntelliJ first. In your WSL terminal:

```bash
cd "/mnt/c/Users/PRME TECH/Desktop/eco_4DAS2/Backend/microservices/notification"
poetry install --no-root
bash run-wsl.sh
```

The launcher runs `app.py` so database initialization and Eureka registration
execute. Use it instead of `flask run`, which bypasses those startup steps.

In WSL, registration first tries localhost (for mirrored networking or a local
Eureka server), then the Windows host IP from the default route. When using the
Windows host, Notification advertises its WSL interface address so the Windows
gateway can reach port 8087. Explicit environment settings remain supported.

RabbitMQ is disabled by default in WSL unless `RABBITMQ_ENABLED=true` or
`RABBITMQ_HOST` is supplied. The notification REST APIs still work. To consume
events from a local WSL broker:

```bash
RABBITMQ_ENABLED=true RABBITMQ_HOST=127.0.0.1 bash run-wsl.sh
```

For a Windows broker, use its reachable host IP in `RABBITMQ_HOST` and provide
the broker's username/password. RabbitMQ's guest account normally accepts only
connections originating on the broker's own host.

## Configuration

- `SERVER_PORT`: default 8087.
- `EUREKA_SERVER_URL` or `EUREKA_URI`: explicit registry URL (disables automatic fallback).
- `WSL_WINDOWS_HOST`: Windows host IP override if automatic detection is unavailable.
- `EUREKA_INSTANCE_HOST` / `EUREKA_INSTANCE_IP`: explicit advertised service address.
- `EUREKA_ENABLED=false`: run REST APIs without discovery.
- `NOTIFICATION_DB_URL`: alternate SQL database URI.
- `RABBITMQ_ENABLED`, `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD`: broker settings.

If an old shell override still points to WSL localhost, clear it to enable
automatic Windows-host fallback:

```bash
unset EUREKA_URI EUREKA_SERVER_URL EUREKA_INSTANCE_HOST EUREKA_INSTANCE_IP
bash run-wsl.sh
```

If Eureka remains unreachable, check that it is running on Windows port 8761
and that Windows Firewall allows traffic from WSL. Changing an application URL
cannot start a stopped registry or open a firewall.

## URLs

- Swagger: http://localhost:8087/apidocs/
- Home: http://localhost:8087/ (redirects to Swagger)
- Health: http://localhost:8087/health
- Metrics: http://localhost:8087/actuator/prometheus
- Gateway Swagger: http://localhost:8030/swagger-ui.html (select notification)

## Tests

`poetry run python -m unittest discover -s tests -v` checks Windows-host fallback,
advertised addresses, heartbeat recovery, the Swagger redirect, health/metrics,
and notification APIs. Tests use mocked registry requests and an in-memory
database; they do not modify the existing SQLite file.

## Windows Python (optional)

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
$env:RABBITMQ_ENABLED = "false"
.\.venv\Scripts\python.exe app.py
```
