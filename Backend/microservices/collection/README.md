# Collection Service

- **Port:** `8082`
- **Service Name (Eureka):** `collection`
- **Database:** H2 in-memory (`jdbc:h2:mem:collection_db`)

## Domain
`CollectionRequest` (citizen asks for a pickup) -> `CollectionTask` (agent work, 1..n per request) -> `CollectionSchedule` (time window, 0..1 per task).

| Status | Values |
|---|---|
| RequestStatus | PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED |
| TaskStatus | UNASSIGNED, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED |

Flow: create request -> create task (request becomes ACCEPTED) -> assign agent -> start -> complete with collected weight -> request becomes COMPLETED when no task is open.

## Endpoints (all under `/api/collections`)
| Method | Path | Purpose |
|---|---|---|
| GET/POST | `/requests` | list (`status`, `citizenId`) / create |
| GET/PUT/DELETE | `/requests/{id}` | read / update (PENDING only) / delete |
| PATCH | `/requests/{id}/status?status=` | accept, reject, cancel |
| POST/GET | `/requests/{id}/tasks` | create task / list tasks of request |
| GET | `/requests/{id}/recycling-centers` | sync call to Recycling service |
| GET | `/tasks` | list (`status`, `agentId`) |
| GET | `/tasks/{id}` | read task |
| PATCH | `/tasks/{id}/assign?agentId=` | assign agent |
| PATCH | `/tasks/{id}/start` | start |
| PATCH | `/tasks/{id}/complete` | complete `{ "collectedWeight": 12.5 }` |
| PATCH | `/tasks/{id}/cancel` | cancel |
| GET/PUT/DELETE | `/tasks/{id}/schedule` | read / create-or-replace / delete |

## Useful URLs (when running)
- **Swagger UI:** http://localhost:8082/swagger-ui.html
- **H2 Console:** http://localhost:8082/h2 (JDBC URL `jdbc:h2:mem:collection_db`, user `sa`, empty password)
- **API via Gateway:** http://localhost:8080/api/collections/requests

## Run / test
```bash
cd Backend/microservices/collection
./mvnw spring-boot:run     # Eureka is optional: set EUREKA_URI or ignore the registration warnings
./mvnw test
```
