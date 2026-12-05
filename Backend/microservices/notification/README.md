# Notification Service (Python / Flask)

- **Port:** `8087`
- **Service Name (Eureka):** `notification` (`NOTIFICATION`)
- **Eureka Server:** `http://localhost:8761/eureka`

## Setup & Run
```bash
cd Backend/microservices/notification
pip install -r requirements.txt
python app.py
```

## Useful URLs (when running)
- **Swagger UI:** http://localhost:8087/apidocs/
- **Health Check:** http://localhost:8087/health
- **Sample Endpoint (via Gateway):** http://localhost:8080/api/notifications/1
