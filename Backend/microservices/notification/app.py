import os
import time
from flask import Flask, Response, g, jsonify, request
from prometheus_client import CONTENT_TYPE_LATEST, Histogram, generate_latest
from flasgger import Swagger
from consumer import RabbitConsumer
from eureka_client import EurekaClient
from models import Notification, db
from routes import notifications_bp

app = Flask(__name__)

# Dedicated database per service: MySQL in Docker Compose, SQLite fallback locally.
app.config["SQLALCHEMY_DATABASE_URI"] = os.getenv("NOTIFICATION_DB_URL", "sqlite:///notifications.db")
app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False

db.init_app(app)
app.register_blueprint(notifications_bp)

template = {
    "swagger": "2.0",
    "info": {
        "title": "EcoCollect Notification Service",
        "description": "Shared Python/Flask Notification microservice (SQL DB + RabbitMQ consumer + Eureka)",
        "version": "2.0.0",
    },
    "securityDefinitions": {
        "bearerAuth": {
            "type": "apiKey",
            "name": "Authorization",
            "in": "header",
            "description": "JWT Authorization header using the Bearer scheme: Bearer <token>",
        }
    },
}
Swagger(app, template=template)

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


@app.get("/health")
def health():
    """Health check endpoint used by Eureka and Docker"""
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
    """
    return jsonify(message="Hello World from Notification Service")


def seed_initial_data() -> None:
    with app.app_context():
        db.create_all()
        if Notification.query.count() == 0:
            db.session.add(
                Notification(
                    user_id="citizen",
                    title="Welcome to EcoCollect",
                    message="Your eco-notifications are active. Earn points by reporting waste and joining campaigns!",
                    category="SYSTEM",
                    source_service="notification",
                    status="UNREAD",
                )
            )
            db.session.commit()


def start_background_clients(port: int) -> None:
    if os.getenv("EUREKA_ENABLED", "true").lower() == "true":
        eureka_url = os.getenv("EUREKA_URI", "http://localhost:8761/eureka")
        EurekaClient(app_name="notification", port=port, eureka_url=eureka_url).start()
    RabbitConsumer(app).start()


if __name__ == "__main__":
    seed_initial_data()
    port = int(os.getenv("SERVER_PORT", "8087"))
    debug = os.getenv("FLASK_DEBUG", "false").lower() == "true"
    if not debug or os.environ.get("WERKZEUG_RUN_MAIN") == "true":
        start_background_clients(port)
    app.run(host="0.0.0.0", port=port, debug=debug)
