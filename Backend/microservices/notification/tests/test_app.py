import os
import unittest
from unittest.mock import patch

# Test requests use an isolated in-memory database, never the user's SQLite file.
with patch.dict(os.environ, {"NOTIFICATION_DB_URL": "sqlite:///:memory:"}):
    import app as notification_app


class NotificationAppTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        notification_app.app.config["TESTING"] = True
        notification_app.seed_initial_data()
        cls.client = notification_app.app.test_client()

    def test_home_opens_swagger(self):
        response = self.client.get("/")
        self.assertEqual(response.status_code, 302)
        self.assertEqual(response.headers["Location"], "/apidocs/")
        self.assertEqual(self.client.get("/apidocs/").status_code, 200)

    def test_health_and_metrics_are_available(self):
        self.assertEqual(self.client.get("/health").json, {"status": "UP"})
        response = self.client.get("/actuator/prometheus")
        self.assertEqual(response.status_code, 200)
        self.assertIn(b"http_server_requests_seconds", response.data)

    def test_notification_api_works_without_a_token(self):
        response = self.client.post("/api/notifications", json={
            "userId": "wsl-test",
            "title": "WSL notification",
            "message": "Delivery works",
        })
        self.assertEqual(response.status_code, 201)
        items = self.client.get("/api/notifications/wsl-test").json
        self.assertTrue(any(item["title"] == "WSL notification" for item in items))

    def test_invalid_notification_returns_validation_error(self):
        self.assertEqual(self.client.post("/api/notifications", json={}).status_code, 400)

    def test_background_registration_receives_fallback_urls(self):
        with patch("app.eureka_urls", return_value=[
            "http://localhost:8761/eureka", "http://172.18.64.1:8761/eureka",
        ]), patch("app.EurekaClient") as eureka, patch("app.RabbitConsumer") as rabbit:
            notification_app.start_background_clients(8087)
            self.assertEqual(eureka.call_args.kwargs["fallback_eureka_urls"],
                             ["http://172.18.64.1:8761/eureka"])
            eureka.return_value.start.assert_called_once()
            rabbit.return_value.start.assert_called_once()
