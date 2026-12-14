<<<<<<< HEAD
import json
import os
import threading
import pika
from models import Notification, NotificationPreference, db
from network_config import rabbitmq_enabled, rabbitmq_host

EXCHANGE_NAME = "ecocollect.events"
QUEUE_NAME = "ecocollect.notifications"


class RabbitConsumer:
    """Background RabbitMQ consumer that persists EcoCollect domain events as notifications."""

    def __init__(self, app):
        self.app = app
        self._stop_event = threading.Event()
        self._thread: threading.Thread | None = None

    def start(self) -> None:
        if not rabbitmq_enabled():
            print("[RabbitMQ] Consumer disabled. Set RABBITMQ_ENABLED=true and configure the broker to enable events.")
            return
        if self._thread and self._thread.is_alive():
            return
        self._thread = threading.Thread(target=self._run_loop, daemon=True, name="rabbitmq-consumer")
        self._thread.start()

    def _run_loop(self) -> None:
        host = rabbitmq_host()
        port = int(os.getenv("RABBITMQ_PORT", "5672"))
        user = os.getenv("RABBITMQ_USER", "guest")
        password = os.getenv("RABBITMQ_PASSWORD", "guest")

        credentials = pika.PlainCredentials(user, password)
        params = pika.ConnectionParameters(host=host, port=port, credentials=credentials, heartbeat=30)

        while not self._stop_event.is_set():
            try:
                connection = pika.BlockingConnection(params)
                channel = connection.channel()
                channel.exchange_declare(exchange=EXCHANGE_NAME, exchange_type="topic", durable=True)
                channel.queue_declare(queue=QUEUE_NAME, durable=True)
                channel.queue_bind(exchange=EXCHANGE_NAME, queue=QUEUE_NAME, routing_key="#")

                def on_message(ch, method, properties, body):
                    try:
                        payload = json.loads(body.decode("utf-8"))
                        self._handle_event(method.routing_key, payload)
                    except Exception as exc:
                        print(f"[RabbitMQ] Failed to handle message: {exc}")
                    finally:
                        ch.basic_ack(delivery_tag=method.delivery_tag)

                channel.basic_qos(prefetch_count=10)
                channel.basic_consume(queue=QUEUE_NAME, on_message_callback=on_message)
                print(f"[RabbitMQ] Listening on {host}:{port} exchange={EXCHANGE_NAME} queue={QUEUE_NAME}")
                channel.start_consuming()
            except Exception as exc:
                print(f"[RabbitMQ] Connection/consume error ({host}:{port}): {exc}. Retrying in 10s...")
                self._stop_event.wait(10)

    def _handle_event(self, routing_key: str, payload: dict) -> None:
        user_id = str(payload.get("userId") or payload.get("citizenId") or "citizen").strip()
        title = str(payload.get("title") or f"EcoCollect Event: {routing_key}")[:160]
        message = str(payload.get("message") or json.dumps(payload))[:600]
        category = str(payload.get("category") or routing_key.split(".")[0].upper())[:50]
        source_service = str(payload.get("sourceService") or routing_key.split(".")[0])[:80]

        with self.app.app_context():
            pref = NotificationPreference.query.filter_by(user_id=user_id).first()
            if pref and not pref.in_app_enabled:
                return
            notif = Notification(
                user_id=user_id,
                title=title,
                message=message,
                category=category,
                source_service=source_service,
                status="UNREAD",
            )
            db.session.add(notif)
            db.session.commit()
=======
# RabbitMQ consumer for business events (to be implemented)
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
