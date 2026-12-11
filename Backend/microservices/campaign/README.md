# Campaign Service

- **Port:** `8084`
- **Service Name (Eureka):** `campaign`
- **Database:** H2 in-memory (`jdbc:h2:mem:campaign_db`)

## Useful URLs (when running)
- **Swagger UI:** http://localhost:8084/swagger-ui.html
- **H2 Console:** http://localhost:8084/h2
  - JDBC URL: `jdbc:h2:mem:campaign_db`
  - User Name: `sa`
  - Password: *(leave empty)*
- **API via Gateway:** http://localhost:8030/api/campaigns
