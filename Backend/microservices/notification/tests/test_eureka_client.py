import unittest
from unittest.mock import Mock, patch

import requests
from eureka_client import EurekaClient


class EurekaClientTests(unittest.TestCase):
    def setUp(self):
        self.session = Mock()
        session_patch = patch("eureka_client.requests.Session", return_value=self.session)
        address_patch = patch("eureka_client.registration_address", side_effect=lambda url, *_:
            ("localhost", "127.0.0.1") if "localhost" in url
            else ("172.18.73.238", "172.18.73.238"))
        session_patch.start()
        address_patch.start()
        self.addCleanup(session_patch.stop)
        self.addCleanup(address_patch.stop)
        self.client = EurekaClient(
            "notification", 8087,
            fallback_eureka_urls=["http://172.18.64.1:8761/eureka"],
        )

    def test_registration_falls_back_to_windows(self):
        self.session.post.side_effect = [
            requests.ConnectionError("localhost refused"),
            Mock(status_code=204),
        ]
        self.assertTrue(self.client.register())
        self.assertEqual(self.client.eureka_url, "http://172.18.64.1:8761/eureka")
        self.assertEqual(self.client.host_name, "172.18.73.238")
        payload = self.session.post.call_args.kwargs["json"]["instance"]
        self.assertEqual(payload["hostName"], "172.18.73.238")
        self.assertEqual(payload["port"]["$"], 8087)
        self.assertEqual(payload["homePageUrl"], "http://172.18.73.238:8087/apidocs/")
        self.assertFalse(self.session.trust_env)

    def test_heartbeat_connection_failure_allows_reregistration(self):
        self.client._registered = True
        self.session.put.side_effect = requests.ConnectionError("registry unavailable")
        self.assertFalse(self.client.send_heartbeat())
        self.assertFalse(self.client._registered)

    def test_missing_lease_allows_reregistration(self):
        self.client._registered = True
        self.session.put.return_value = Mock(status_code=404)
        self.assertFalse(self.client.send_heartbeat())
        self.assertFalse(self.client._registered)

    def test_successful_heartbeat_keeps_registration(self):
        self.client._registered = True
        self.session.put.return_value = Mock(status_code=200)
        self.assertTrue(self.client.send_heartbeat())
        self.assertTrue(self.client._registered)
