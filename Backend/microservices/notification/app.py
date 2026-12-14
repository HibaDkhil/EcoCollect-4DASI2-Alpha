import os
import time
from flask import Flask, Response, g, jsonify, redirect, request
from prometheus_client import CONTENT_TYPE_LATEST, Histogram, generate_latest
from flasgger import Swagger
from eureka_client import EurekaClient
<<<<<<< HEAD
from network_config import eureka_urls
from models import Notification, db
from routes import notifications_bp

app = Flask(__name__)

# Dedicated local SQLite database; NOTIFICATION_DB_URL can select a local MySQL server.
app.config["SQLALCHEMY_DATABASE_URI"] = os.getenv("NOTIFICATION_DB_URL", "sqlite:///notifications.db")
app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False

db.init_app(app)
app.register_blueprint(notifications_bp)

=======

app = Flask(__name__)

>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
template = {
    "swagger": "2.0",
    "info": {
        "title": "EcoCollect Notification Service",
<<<<<<< HEAD
        "description": "Shared Python/Flask Notification microservice (SQL DB + RabbitMQ consumer + Eureka)",
        "version": "2.0.0",
=======
        "description": "Notification microservice for EcoCollect",
        "version": "1.0.0",
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
    },
}
Swagger(app, template=template)

# --- Monitoring (Prometheus/Grafana) ---
# Same metric name as the Spring services, so the Grafana HTTP panels also show this service.
REQUEST_LATENCY = Histogram(
    "http_server_requests_seconds",
    "HTTP server requests",
    ["method", "uri", "status"],
)


@app.before_request
def start_timer():
    g.start_time = time.perf_counter()


@app.after_request
def record_metrics(response):
    if request.path != "/actuator/prometheus" and hasattr(g, "start_time"):
        uri = request.url_rule.rule if request.url_rule else "UNKNOWN"
        REQUEST_LATENCY.labels(request.method, uri, str(response.status_code)).observe(
            time.perf_counter() - g.start_time
        )
    return response


@app.get("/actuator/prometheus")
def prometheus_metrics():
    """Metrics endpoint scraped by Prometheus"""
    return Response(generate_latest(), content_type=CONTENT_TYPE_LATEST)


@app.get("/")
def index():
    return redirect("/apidocs/")


@app.get("/health")
def health():
<<<<<<< HEAD
    """Health check endpoint used by Eureka and local monitoring"""
=======
    """Health check endpoint used by Eureka"""
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
    return jsonify(status="UP")


@app.get("/info")
def info():
    """Service metadata endpoint"""
    return jsonify(service="notification", port=int(os.getenv("SERVER_PORT", "8087")))


@app.get("/hello")
def hello():
    """Hello World
    ---
    tags:
      - Hello
    responses:
      200:
        description: Returns Hello World
        schema:
          type: object
          properties:
            message:
              type: string
              example: Hello World
    """
    return jsonify(message="Hello World")


@app.get("/api/notifications/<user_id>")
def get_notifications(user_id):
    """Get a user's notifications
    ---
    tags:
      - Notifications
    parameters:
      - name: user_id
        in: path
        type: string
        required: true
        description: User id (the Keycloak sub)
        default: "1"
    responses:
      200:
        description: List of notifications (sample data for now)
    """
    return jsonify([
        {
            "id": 1,
            "userId": user_id,
            "title": "Collection completed",
            "message": "Your waste collection has been completed.",
            "status": "UNREAD",
        }
    ])


<<<<<<< HEAD
def start_background_clients(port: int) -> None:
    if os.getenv("EUREKA_ENABLED", "true").lower() == "true":
        urls = eureka_urls()
        EurekaClient(
            app_name="notification", port=port,
            eureka_url=urls[0], fallback_eureka_urls=urls[1:],
        ).start()
    RabbitConsumer(app).start()
=======
def start_eureka(port: int) -> None:
    if os.getenv("EUREKA_ENABLED", "true").lower() != "true":
        return
    eureka_url = os.getenv("EUREKA_URI", "http://localhost:8761/eureka")
    client = EurekaClient(app_name="notification", port=port, eureka_url=eureka_url)
    client.start()
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)


if __name__ == "__main__":
    port = int(os.getenv("SERVER_PORT", "8087"))
    debug = os.getenv("FLASK_DEBUG", "true").lower() == "true"
    # Avoid registering twice when Flask's debug reloader spawns parent + child processes.
    if not debug or os.environ.get("WERKZEUG_RUN_MAIN") == "true":
        start_eureka(port)
    app.run(host="0.0.0.0", port=port, debug=debug)
