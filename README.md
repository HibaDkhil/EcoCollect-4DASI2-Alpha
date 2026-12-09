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
| **Rayen Hbili** | Impact Analytics Service (`impact-analytics`) | `8086` | MongoDB 7 (`impact_db`) |
| **Whole Team** | Notification Service (`notification` – Python/Flask + RabbitMQ) | `8087` | MySQL 8 (`notification_db`, SQLite local fallback) |

### Infrastructure Components
- **Eureka Discovery Server** (`8761`)
- **Spring Cloud API Gateway** (`8080`) — JWT resource server + `lb://` dynamic routing + aggregated Swagger UI
- **Keycloak** (`8180`) — OIDC/JWT authentication & RBAC (`ecocollect` realm)
- **RabbitMQ** (`5672` / Management `15672`) — asynchronous domain event broker (`ecocollect.events`)
- **Angular 20 Frontend** (`4200`) — calls APIs exclusively through the API Gateway

---

## 2. Repository Structure

```text
EcoCollect-4DASI2-Alpha/
├── Backend/
│   ├── ApiGateway/                 # Spring Cloud Gateway + Keycloak JWT + Aggregated Swagger
│   ├── eureka/eureka/              # Netflix Eureka Discovery Server
│   ├── docker-compose.yml          # Full stack orchestration (DBs, Keycloak, RabbitMQ, Eureka, Gateway, Services, Frontend)
│   └── microservices/
│       ├── report/
│       ├── collection/
│       ├── recycling/
│       ├── campaign/
│       ├── reward/
│       ├── impact-analytics/
│       └── notification/           # Shared Python/Flask + RabbitMQ microservice
├── Frontend/                       # Angular 20 + keycloak-js + Nginx proxy
├── Documentation/
│   ├── Diagrams/                   # Architecture & domain class diagrams
│   ├── Presentation/               # Defence slides (EcoCollect_Defence_Slides.html)
│   ├── EcoCollect.postman_collection.json
│   └── ecocollect-realm.json       # Exported Keycloak realm with roles & test users
├── monitoring/                     # Optional Prometheus & Grafana stack
└── README.md
```

---

## 3. How to Run the Project

### Option A: Run Everything with Docker Compose (Recommended for Defence)

From the repository root:

```bash
docker compose -f Backend/docker-compose.yml up --build
```

Wait until all services are healthy and registered in Eureka (`http://localhost:8761`).

To stop and clean up:

```bash
docker compose -f Backend/docker-compose.yml down -v
```

### Option B: Run Individual Services Locally (Development / Tests)

- **Java tests (no Docker required):**
  ```bash
  cd Backend/microservices
  ./mvnw test
  ```
- **API Gateway tests:**
  ```bash
  cd Backend/ApiGateway
  ./mvnw test
  ```
- **Notification (Python/Flask) locally:**
  ```bash
  cd Backend/microservices/notification
  pip install -r requirements.txt
  python app.py
  ```

---

## 4. Ports & Key URLs

| Component | URL | Notes |
|---|---|---|
| **Frontend (Angular)** | `http://localhost:4200` | Sign in with Keycloak |
| **API Gateway** | `http://localhost:8080` | All `/api/**` calls require a Bearer JWT |
| **Aggregated Swagger UI (via Gateway)** | `http://localhost:8080/swagger-ui.html` | Switch between all 7 services + Authorize with JWT |
| **Eureka Dashboard** | `http://localhost:8761` | Service registry |
| **Keycloak Console** | `http://localhost:8180` | Admin: `admin` / `admin`, Realm: `ecocollect` |
| **RabbitMQ Management** | `http://localhost:15672` | User: `guest` / `guest` |
| **Report Service** | `http://localhost:8081` | H2 console: `/h2` |
| **Collection Service** | `http://localhost:8082` | H2 console: `/h2` |
| **Recycling Service** | `http://localhost:8083` | MySQL on host port `3307` |
| **Campaign Service** | `http://localhost:8084` | H2 console: `/h2` |
| **Reward Service** | `http://localhost:8085` | H2 console: `/h2` |
| **Impact Analytics Service** | `http://localhost:8086` | MongoDB on host port `27018` |
| **Notification Service** | `http://localhost:8087` | MySQL on host port `3308` |

---

## 5. Keycloak Test Accounts (`ecocollect` Realm)

| Username | Password | Role(s) | Typical Permissions |
|---|---|---|---|
| `citizen` | `citizen123` | `CITIZEN` | View data, create reports & collection requests, join campaigns, redeem rewards |
| `agent` | `agent123` | `AGENT` | Update report status, create/start/complete collection tasks, log impact events |
| `recycler` | `recycler123` | `RECYCLER` | Manage recycling centers & record material drop-offs |
| `organizer` | `organizer123` | `ORGANIZER` | Create, update, and delete campaigns |
| `admin` | `admin123` | `ADMIN` (+ all roles) | Full access across all endpoints including deleting reports & managing reward catalog |

---

## 6. Inter-Service Communication & Demo Scenarios

1. **Keycloak Security (`401` & `403`):**
   - Requesting `GET http://localhost:8080/api/reports` without a token returns `401 Unauthorized`.
   - Requesting `DELETE http://localhost:8080/api/reports/1` or `POST http://localhost:8080/api/campaigns` with a `citizen` token returns `403 Forbidden`.
2. **Synchronous Communication (Eureka + OpenFeign / LoadBalanced RestClient):**
   - `collection` → `recycling`: `GET /api/collections/requests/{id}/recycling-centers` calls `http://recycling/api/recycling/centers/nearby`. Stopping `recycling` triggers a clean `503 Service Unavailable`.
   - `campaign` → `reward`: `POST /api/campaigns/{id}/participate` awards 30 eco-points via OpenFeign (`@FeignClient("reward")`). Stopping `reward` triggers a graceful fallback (`rewardServiceFallback: true`).
   - `collection` → `reward` & `recycling` → `reward` / `impact-analytics`: OpenFeign calls with fallbacks.
3. **Asynchronous Communication (RabbitMQ):**
   - `report`, `collection`, `campaign`, and `recycling` publish domain events to the `ecocollect.events` topic exchange.
   - `notification` (Flask) consumes events in a background `pika` consumer and stores notifications in MySQL.

---

## 7. Changes from Checkpoint 1 Design

1. **Removed Spring Cloud Config Server:** Replaced by Docker Compose environment variables (`EUREKA_URI`, `RABBITMQ_HOST`, `KEYCLOAK_JWK_SET_URI`, DB connection strings) to reduce startup complexity and dependencies.
2. **Confirmed Impact Analytics Database:** Finalized on **MongoDB 7** (`impact_db`) instead of PostgreSQL.
3. **Shared Notification Microservice Technology:** Implemented as a polyglot **Python/Flask** microservice with SQLAlchemy (MySQL in Docker), custom Eureka REST registration (`eureka_client.py`), Flasgger OpenAPI, Prometheus metrics, and a **RabbitMQ** `pika` consumer.
4. **Centralized Gateway Security & OpenAPI Aggregation:** Added Keycloak OAuth2 Resource Server JWT + RBAC validation and unified Swagger UI (`springdoc-openapi-starter-webflux-ui`) directly on the API Gateway.
