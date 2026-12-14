# 🌱 EcoCollect – Smart Environmental Waste Management Platform

## 1. Project Overview

**EcoCollect** is a smart environmental platform designed to improve waste management, encourage recycling, and promote citizen participation in environmental protection.

The platform connects citizens, administrators, waste collection agents, recycling organizations, and environmental campaign organizers through a centralized application based on a **Microservices Architecture**.

<<<<<<< HEAD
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
=======
It provides a set of independent services that allow users to report environmental problems, request waste collection, locate recycling centers, participate in environmental campaigns, earn rewards, and monitor environmental impact.

## 2. Problem Statement
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)

Waste management and environmental protection face several challenges:

- Illegal waste dumping and environmental pollution.
- Overflowing garbage bins and inefficient waste collection.
- Difficulties coordinating waste collection operations.
- Limited access to recycling information and centers.
- Insufficient citizen participation in environmental initiatives.
- Lack of centralized environmental statistics and impact monitoring.

Traditional approaches often rely on disconnected systems, making coordination and monitoring difficult.

EcoCollect addresses these challenges by bringing the main environmental services together in one digital platform.

## 3. Project Objectives

The main objectives of EcoCollect are to:

- Facilitate the reporting of environmental problems.
- Improve waste collection coordination and management.
- Encourage recycling through accessible information about recycling centers and materials.
- Promote environmental campaigns and citizen participation.
- Motivate citizens through eco-points, badges, and rewards.
- Monitor environmental activities and measure their impact.
- Provide a modular, scalable, and maintainable software architecture.

## 4. Main Actors

| Actor | Description |
|---|---|
| Citizen | Reports environmental problems, requests collection, joins campaigns, and earns rewards. |
| Administrator | Manages platform operations and supervises environmental activities. |
| Collection Agent | Handles waste collection assignments and updates their status. |
| Recycling Organization | Manages recycling centers and accepted materials. |
| Campaign Organizer | Creates environmental campaigns and monitors participation. |

## 5. Main Functionalities

EcoCollect provides the following functionalities:

1. **Environmental Reporting:** Citizens can report illegal dumping, overflowing bins, pollution, and other environmental incidents.
2. **Waste Collection Management:** Users can submit collection requests, while administrators coordinate schedules and assign collection agents.
3. **Recycling Management:** Users can discover recycling centers and available recycling materials.
4. **Environmental Campaigns:** Organizations can create campaigns, define activities and objectives, and allow citizens to participate.
5. **Rewards and Gamification:** Citizens can earn eco-points, receive badges, and participate in environmental leaderboards.
6. **Environmental Impact Analytics:** The platform collects and analyzes environmental data to monitor activities and estimate environmental impact.

## 6. Microservices Architecture

EcoCollect follows a microservices architecture. Each business microservice has its own responsibilities, business logic, API, and database.

### 6.1 Microservices Breakdown

| Microservice | Main Responsibilities | Database |
|---|---|---|
| Report Service | Manages environmental reports, incident descriptions, locations, and report statuses. | H2/MySQL |
| Collection Service | Manages waste collection requests, schedules, agent assignments, and collection statuses. | H2/MySQL |
| Recycling Service | Manages recycling centers, accepted materials, and recycling information. | MySQL |
| Campaign Service | Manages environmental campaigns, citizen participation, campaign activities, and objectives. | H2/MySQL |
| Reward Service | Manages eco-points, rewards, badges, transactions, and leaderboards. | H2/MySQL |
| Impact Analytics Service | Collects and analyzes environmental data, statistics, and impact indicators. | MongoDB / PostgreSQL (to be confirmed) |
| Notification | Shared business functionality developed and maintained by the team. | MySQL |

### 6.2 Team Responsibilities

| Student | Assigned Microservice |
|---|---|
| Seif Meddeb  | Report Service |
| Nour Mourali | Collection Service |
| Fatma Mdaghi | Recycling Service |
| Hiba Dkhil   | Campaign Service |
| Islem Medfai | Reward Service |
| Rayen Hbili  | Impact Analytics Service |
| Whole Team   | Common Microservice and shared architecture |

Each student is responsible for designing and developing their assigned microservice, including its entities, class diagram, database, REST APIs, and interactions with other services.

The common microservice and shared infrastructure are coordinated by the entire team.

## 7. Database Management

EcoCollect follows the **Database per Service** principle.

Each microservice owns and manages its own database. A microservice must not directly access or modify another microservice's database.

The proposed database distribution is:

- Report Service → H2
- Collection Service → H2
- Recycling Service → MySQL
- Campaign Service → H2
- Reward Service → H2
- Impact Analytics Service → MongoDB or PostgreSQL (pending confirmation)

This approach ensures service independence and reduces coupling between business components.

## 8. Communication Between Microservices

The platform uses two main communication approaches.

### 8.1 Synchronous Communication – REST APIs

Synchronous communication is used when a service needs an immediate response from another service.

Example:

**Frontend → API Gateway → Campaign Service → Campaign Database → Response**

The caller waits until the requested operation has been processed and a response is returned.

### 8.2 Asynchronous Communication – Message Broker

Asynchronous communication allows services to exchange events without requiring the publisher to wait for each consumer to finish processing.

RabbitMQ is the proposed message broker, subject to final team confirmation.

Example:

When a citizen completes an environmental campaign:

1. Campaign Service publishes a `CampaignParticipationCompleted` event.
2. Reward Service consumes the event and processes the reward calculation.
3. Impact Analytics Service consumes the event and updates environmental statistics.

Each service processes the event independently and maintains its own data.

**Important:** Services communicate through APIs or events, not through direct access to each other's databases.

## 9. Global Architecture

The proposed architecture contains the following components:

- **Frontend:** User interface through which citizens and administrators access the platform.
- **API Gateway:** Central entry point that routes incoming requests to the appropriate microservice.
- **Keycloak:** Authentication and authorization management.
- **Eureka Discovery Server:** Service registration and discovery.
- **Spring Cloud Config Server:** Centralized configuration management.
- **Business Microservices:** The six main services and the common microservice.
- **Independent Databases:** Each service manages its own database.
- **RabbitMQ:** Proposed asynchronous communication infrastructure.
- **Docker:** Containerization and deployment support.

### Architecture Diagram

```mermaid
flowchart TB
    User["Citizens / Administrators / Organizations"]
    Frontend["Frontend Application"]

    Gateway["API Gateway"]
    Keycloak["Keycloak - Authentication"]
    Eureka["Eureka - Service Discovery"]
    Config["Spring Cloud Config Server"]
    Rabbit["RabbitMQ - Message Broker"]

    User --> Frontend
    Frontend --> Gateway
    Gateway <--> Keycloak
    Gateway --> Report
    Gateway --> Collection
    Gateway --> Recycling
    Gateway --> Campaign
    Gateway --> Reward
    Gateway --> Analytics
    Gateway --> Common

    subgraph Services["Business Microservices"]
        Report["Report Service"]
        Collection["Collection Service"]
        Recycling["Recycling Service"]
        Campaign["Campaign Service"]
        Reward["Reward Service"]
        Analytics["Impact Analytics Service"]
        Common["Common Microservice"]
    end

    Report --> DB1[("H2")]
    Collection --> DB2[("H2")]
    Recycling --> DB3[("MySQL")]
    Campaign --> DB4[("H2")]
    Reward --> DB5[("H2")]
    Analytics --> DB6[("MongoDB / PostgreSQL")]
    Common --> DB7[("Database to be defined")]

    Services -. "Registration / Discovery" .-> Eureka
    Services -. "Configuration" .-> Config
    Campaign -. "Publish events" .-> Rabbit
    Rabbit -. "Consume events" .-> Reward
    Rabbit -. "Consume events" .-> Analytics
```

*Note: This is the proposed logical architecture. Final service routes, database choices, event contracts, and common-service responsibilities will be updated after team validation.*

## 10. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main backend programming language |
| Swagger / OpenAPI | REST API documentation |
| Spring Boot | Development of independent backend microservices |
| Spring Cloud Gateway | API routing and gateway management |
| Netflix Eureka | Service discovery |
| Spring Cloud Config | Centralized configuration |
| Keycloak | Authentication and authorization |
| H2 Database | Lightweight relational database for selected services |
| MySQL | Relational database for Recycling Service |
| MongoDB / PostgreSQL | Proposed database for Impact Analytics |
| RabbitMQ | Proposed asynchronous messaging |
| Docker | Application containerization |
| Docker Compose | Running and coordinating application containers |
| Git and GitHub | Source code management and collaboration |

Frontend technologies: **[To be completed by the team]**

## 11. GitHub Repository Organization

The project repository is organized as follows:

```text
EcoCollect/
│
├── Backend/
<<<<<<< HEAD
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
=======
│   ├── report-service/
│   ├── collection-service/
│   ├── recycling-service/
│   ├── campaign-service/
│   ├── reward-service/
│   ├── impact-analytics-service/
│   ├── common-service/
│   │
│   ├── api-gateway/
│   ├── discovery-server/
│   └── config-server/
│
├── Frontend/
│
├── Documentation/
│   ├── Technical-Document/
│   ├── Diagrams/
│   └── Presentation/
│
├── docker-compose.yml
├── README.md
└── .gitignore
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
```

Each student contributes to their assigned microservice. Shared infrastructure and documentation are maintained collaboratively.

## 12. Installation and Execution

<<<<<<< HEAD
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
=======
### Prerequisites

Before running the project, install:

- Java JDK 17 or the version selected by the team.
- Maven.
- Git.
- Docker and Docker Compose.
- Node.js and npm, if required by the frontend.
- An IDE such as IntelliJ IDEA.

### Clone the Repository

```bash
git clone <GITHUB_REPOSITORY_URL>
cd EcoCollect
```

### Run Using Docker Compose

After the team has configured the Docker Compose file:

```bash
docker compose up --build
```

To stop the containers:

```bash
docker compose down
```

### Run an Individual Spring Boot Microservice

Navigate to the desired microservice directory:

```bash
cd Backend/campaign-service
```

Run it using Maven:

```bash
mvn spring-boot:run
```

Repeat the process for other services when their configurations are ready.

**Note:** Exact ports, environment variables, database configuration, Keycloak settings, and service startup order will be documented once the integration configuration is finalized.

### API Documentation

Swagger/OpenAPI documentation will be available for each configured microservice.

Example:

```text
http://localhost:<SERVICE_PORT>/swagger-ui.html
```

Replace `<SERVICE_PORT>` with the actual port assigned to the service.

## 13. Development Methodology

The project is developed collaboratively through the following stages:

1. Requirements analysis and project planning.
2. Microservices identification and responsibility distribution.
3. Database and class diagram design.
4. REST API contract definition.
5. Individual microservice implementation.
6. Shared infrastructure development.
7. Microservices integration and communication.
8. Testing and debugging.
9. Documentation and final presentation.

## 14. Project Status

**Current phase:** Microservices design and architecture validation.

The team is defining service responsibilities, entities, database choices, API contracts, communication mechanisms, and the overall architecture before proceeding with full business implementation.

Further implementation and integration will follow the validation of the proposed design.

---

**EcoCollect – Together for a Cleaner and Smarter Environment.** 🌍
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
