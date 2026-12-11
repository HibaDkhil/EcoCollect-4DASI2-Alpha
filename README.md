# EcoCollect – Smart Environmental Waste Management Platform

**EcoCollect** is a microservices-based smart waste management, collection coordination, recycling, campaign, reward, and environmental impact analytics platform built for **Checkpoint 2 (v2.0)**.

---

## 1. Team & Microservices Architecture

| Student | Microservice | Port | Database |
|---|---|---|---|
| **Seif Meddeb** | Report Service (`report`) | `8081` | H2 (`report_db`) |
| **Nour Mourali** | Collection Service (`collection`) | `8082` | H2 (`collection_db`) |
| **Fatma Mdaghi** | Recycling Service (`recycling`) | `8083` | MySQL 8 (`recycling_db`) |
| **Hiba Dkhil** | Campaign Service (`campaign`) | `8084` | H2 (`campaign_db`) |
| **Islem Medfai** | Reward Service (`reward`) | `8085` | H2 (`reward_db`) |
| **Rayen Hbili** | Impact Analytics Service (`impact-analytics`) | `8090` | MongoDB 7 (`impact_db`) |
| **Whole Team** | Notification Service (`notification` – Python/Flask + RabbitMQ) | `8087` | SQLite locally (optional MySQL `notification_db`) |

### Infrastructure Components
- **Eureka Discovery Server** (`8761`)
- **Spring Cloud API Gateway** (`8030`) — `lb://` dynamic routing + aggregated Swagger UI
- **RabbitMQ** (`5672` / Management `15672`) — asynchronous domain event broker (`ecocollect.events`)
- **Angular 20 Frontend** (`4200`) — calls APIs exclusively through the API Gateway

---

## 2. Repository Structure

```text
EcoCollect-4DASI2-Alpha/
├── Backend/
│   ├── ApiGateway/                 # Spring Cloud Gateway + Aggregated Swagger
│   ├── eureka/eureka/              # Netflix Eureka Discovery Server
│   ├── local-setup/mysql.sql        # Local MySQL database and user setup
│   └── microservices/
│       ├── report/
│       ├── collection/
│       ├── recycling/
│       ├── campaign/
│       ├── reward/
│       ├── impact-analytics/
│       └── notification/           # Shared Python/Flask + RabbitMQ microservice
├── Frontend/                       # Angular 20
├── Documentation/
│   ├── Diagrams/                   # Architecture & domain class diagrams
│   ├── Presentation/               # Defence slides (EcoCollect_Defence_Slides.html)
│   ├── EcoCollect.postman_collection.json
├── monitoring/                     # Docker Compose for Prometheus & Grafana only
└── README.md
```

---

## 3. How to Run the Project

### Install local dependencies

- Java 17 for the Spring Boot services.
- Node.js 20.19+ or 22.12+ and npm for Angular 20.
- Python 3.10+ for Notification.
- MySQL 8, listening on localhost:3306.
- MongoDB 7, listening on localhost:27017.
- RabbitMQ with Erlang, listening on localhost:5672.

The applications and infrastructure above run as local processes or Windows
services. Docker is used only for optional Prometheus/Grafana monitoring.

### 1. Prepare MySQL and MongoDB

Start the local MySQL Windows service (WAMP users: start the MySQL service
from the WAMP tray menu). Recycling defaults to MySQL at 127.0.0.1:3306,
username `root`, and an empty password, matching a standard local WAMP setup.
The JDBC URL creates `recycling_db` if it does not exist.

If root has a password, set `RECYCLING_DB_PASSWORD` in Recycling's IntelliJ
run configuration. For another account, also set `RECYCLING_DB_USERNAME`.
`RECYCLING_DB_URL` can override the complete JDBC URL.
For an optional dedicated account, execute `Backend/local-setup/mysql.sql`
as a database administrator and configure username `eco` and password `eco_dev`
(or the account's existing password).

Start the local MongoDB Windows service. Impact Analytics connects to
`mongodb://localhost:27017/impact_db`; MongoDB creates the database on the
first write. Override `IMPACT_MONGODB_URI` if authentication or another host
is required.

Remove old run-configuration environment overrides that still reference
container hostnames or database ports 3307/27018.

### 2. Start RabbitMQ

Start RabbitMQ's local Windows service. Enable its management plugin if desired
with `rabbitmq-plugins.bat enable rabbitmq_management`.
The application defaults use localhost:5672 and guest/guest.

### 3. Start the Java applications

In IntelliJ, run `EurekaApplication` from `Backend/eureka/eureka` first.
Then run the domain-service `*Application` classes and
`ApiGatewayApplication`, each as a separate process.

Alternatively, open a terminal in each Java project and run:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux/macOS with Java 17, use `./mvnw spring-boot:run`.
Confirm the applications are UP at http://localhost:8761/.
The gateway uses port **8030** and Impact Analytics uses **8090**.
Other service ports are listed below.

### 4. Start Notification

From the repository root, in a separate PowerShell terminal:

```powershell
cd Backend\microservices\notification
py -3 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe app.py
```

Notification uses its local SQLite database by default, so it needs no separate
database server. `NOTIFICATION_DB_URL` can select a local MySQL database instead.
It registers with Eureka and consumes events from the local RabbitMQ server.
To run without the event consumer temporarily, set
`$env:RABBITMQ_ENABLED = "false"` before launching it.

### 5. Start Angular

In another terminal:

```powershell
cd Frontend
npm install
npm start
```

Open http://localhost:4200/. Both frontend environment files point to the local
gateway at http://localhost:8030/api. The gateway's CORS configuration permits
the frontend on localhost:4200. All APIs are public; no login or bearer token is required.

### 6. Optional monitoring

Only Prometheus and Grafana run in Docker:

```powershell
docker compose -f monitoring/docker-compose.yml up -d
```

See `monitoring/README.md` for dashboards and scrape targets. Stopping these
containers does not stop the applications, databases or RabbitMQ.

### Tests

From each Java project, run `mvnw.cmd test` (or `./mvnw test` on Linux/macOS).
The Java backend tests use their existing local test configurations.

---

## 4. Ports & Key URLs

| Component | URL | Notes |
|---|---|---|
| **Frontend (Angular)** | `http://localhost:4200` | Local workspace; no login required |
| **API Gateway** | `http://localhost:8030` | Public `/api/**` calls |
| **Aggregated Swagger UI (via Gateway)** | `http://localhost:8030/swagger-ui.html` | Switch between all 7 services; no token needed |
| **Eureka Dashboard** | `http://localhost:8761` | Service registry |
| **RabbitMQ Management** | `http://localhost:15672` | User: `guest` / `guest` |
| **Report Service** | `http://localhost:8081` | H2 console: `/h2` |
| **Collection Service** | `http://localhost:8082` | H2 console: `/h2` |
| **Recycling Service** | `http://localhost:8083` | Local MySQL on port `3306` |
| **Campaign Service** | `http://localhost:8084` | H2 console: `/h2` |
| **Reward Service** | `http://localhost:8085` | H2 console: `/h2` |
| **Impact Analytics Service** | `http://localhost:8090` | Local MongoDB on port `27017` |
| **Notification Service** | `http://localhost:8087` | Local SQLite; optional local MySQL |

---

## 5. Inter-Service Communication & Demo Scenarios

1. **Synchronous Communication (Eureka + OpenFeign / LoadBalanced RestClient):**
   - `collection` → `recycling`: `GET /api/collections/requests/{id}/recycling-centers` calls `http://recycling/api/recycling/centers/nearby`. Stopping `recycling` triggers a clean `503 Service Unavailable`.
   - `campaign` → `reward`: `POST /api/campaigns/{id}/participate` awards 30 eco-points via OpenFeign (`@FeignClient("reward")`). Stopping `reward` triggers a graceful fallback (`rewardServiceFallback: true`).
   - `collection` → `reward` & `recycling` → `reward` / `impact-analytics`: OpenFeign calls with fallbacks.
2. **Asynchronous Communication (RabbitMQ):**
   - `report`, `collection`, `campaign`, and `recycling` publish domain events to the `ecocollect.events` topic exchange.
   - `notification` (Flask) consumes events in a background `pika` consumer and stores notifications in its local SQL database.

---

## 6. Changes from Checkpoint 1 Design

1. **Removed Spring Cloud Config Server:** Replaced by local process environment variables (`EUREKA_URI`, `RABBITMQ_HOST`, DB connection strings) to reduce startup complexity and dependencies.
2. **Confirmed Impact Analytics Database:** Finalized on **MongoDB 7** (`impact_db`) instead of PostgreSQL.
3. **Shared Notification Microservice Technology:** Implemented as a polyglot **Python/Flask** microservice with SQLAlchemy (SQLite locally, optional local MySQL), custom Eureka REST registration (`eureka_client.py`), Flasgger OpenAPI, Prometheus metrics, and a **RabbitMQ** `pika` consumer.
4. **Gateway Routing & OpenAPI Aggregation:** The gateway load-balances public APIs through Eureka and aggregates all seven service Swagger documents. API calls and frontend access require no login or token.
