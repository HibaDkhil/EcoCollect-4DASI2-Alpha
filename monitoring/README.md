# Monitoring: Prometheus + Grafana

Services expose metrics at `/actuator/prometheus` -> Prometheus scrapes them -> Grafana shows the dashboard.

Only Prometheus and Grafana use Docker. Eureka, the gateway, services, databases,
Keycloak, RabbitMQ, and Angular run locally. Scrape targets use
`host.docker.internal` to reach those local processes; gateway port is 8030 and
Impact Analytics port is 8090.

## Run
1. Start Eureka and your services as usual (they run on the host).
2. `cd monitoring && docker compose up -d`
3. Open Grafana: http://localhost:3000 (admin / admin) -> Dashboards -> "EcoCollect - Services & Eureka"
4. Prometheus targets page: http://localhost:9090/targets (every service should be UP)

Stop: `docker compose down`

## Add another service
1. Add to its pom.xml: `io.micrometer:micrometer-registry-prometheus` (and `spring-boot-starter-actuator` if missing).
2. Add to its properties: `management.endpoints.web.exposure.include=health,info,prometheus`
   (API Gateway application.yml: add `prometheus` to `management.endpoints.web.exposure.include`).
3. Its port is already listed in `prometheus/prometheus.yml`.
