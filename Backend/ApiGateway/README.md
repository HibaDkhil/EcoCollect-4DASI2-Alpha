# API Gateway

Run `ApiGatewayApplication` with Java 17 after starting Eureka and the services.
The gateway listens on port **8030** by default (`SERVER_PORT` overrides it).
`GatewayRoutesConfig` contains the explicit routes from public API paths to
Eureka service names. Spring Cloud LoadBalancer resolves each `lb://` URI and
uses round robin when multiple instances of that service are registered.

| Public path | Eureka service |
| --- | --- |
| `/api/reports/**` | `report` |
| `/api/collections/**` | `collection` |
| `/api/recycling/**`, `/api/recycling-centers/**` | `recycling` |
| `/api/campaigns/**` | `campaign` |
| `/api/rewards/**` | `reward` |
| `/api/impact/**`, `/hello_impact` | `impact-analytics` |
| `/api/notifications/**` | `notification` |

API paths and query strings are forwarded unchanged. Automatic discovery
routes are disabled; clients use the public paths above.

## Swagger

Open `http://localhost:8030/swagger-ui.html` and select a service from the list.
The gateway fetches `/v3/api-docs/<service>` through that service's load-balanced
route, rewriting it to `/v3/api-docs` (or `/apispec_1.json` for Flask Notification).
API calls are public and require no token. A 503 normally means no instance is
available in Eureka. `/hello_impact` remains available as a simple public routing check.

## Configuration and multiple PCs

Set `EUREKA_URI` to the registry URL, for example
`http://192.168.1.50:8761/eureka/`, when Eureka runs on another PC.
`EUREKA_SERVER_URL` is also supported and takes precedence over `EUREKA_URI`.
The gateway registers as `API-GATEWAY`, advertising `localhost` by default,
with instance ID `api-gateway:localhost:8030`. For access from another PC, set
`EUREKA_INSTANCE_HOST` to a reachable hostname or LAN IP instead of localhost.
Start Eureka before the gateway and refresh `http://localhost:8761/` to see
its UP instance.
Every service must register an address and port reachable from the gateway.
To use multiple instances, start the same service with the same application
name on distinct ports or PCs and confirm both show UP in Eureka.

## Tests

Run `mvnw.cmd test` on Windows or `./mvnw test` with a local Java 17 installation.
Routing tests use two local backend servers and a test discovery registry to
check API forwarding, query strings, round robin, OpenAPI rewrites, and the
absence of service-name aliases. Access tests check public API access and frontend CORS.
