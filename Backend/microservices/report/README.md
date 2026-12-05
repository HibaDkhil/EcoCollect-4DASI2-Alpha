# Report Service

- **Port:** `8081`
- **Service Name (Eureka):** `report`
- **Database:** H2 in-memory (`jdbc:h2:mem:report_db`)

## Useful URLs (when running)
- **Swagger UI:** http://localhost:8081/swagger-ui.html
- **H2 Console:** http://localhost:8081/h2
  - JDBC URL: `jdbc:h2:mem:report_db`
  - User Name: `sa`
  - Password: *(leave empty)*
- **API via Gateway:** http://localhost:8080/api/reports
