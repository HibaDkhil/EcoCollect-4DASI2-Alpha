import os
import subprocess
import unittest
from types import SimpleNamespace
from unittest.mock import patch

import network_config


class NetworkConfigTests(unittest.TestCase):
    def test_wsl_defaults_include_windows_registry(self):
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.is_wsl", return_value=True), \
                patch("network_config.windows_host", return_value="172.18.64.1"):
            self.assertEqual(network_config.eureka_urls(), [
                "http://localhost:8761/eureka",
                "http://172.18.64.1:8761/eureka",
            ])

    def test_explicit_registry_takes_precedence(self):
        with patch.dict(os.environ, {
            "EUREKA_URI": "http://example:8761/eureka/",
            "EUREKA_SERVER_URL": "http://configured:8761/eureka/",
        }, clear=True):
            self.assertEqual(network_config.eureka_urls(), ["http://configured:8761/eureka"])

    def test_windows_host_from_default_route(self):
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.subprocess.run", return_value=SimpleNamespace(
                    stdout="default via 172.18.64.1 dev eth0 proto kernel"
                )):
            self.assertEqual(network_config.windows_host(), "172.18.64.1")

    def test_proc_route_fallback_without_ip_command(self):
        routes = "Iface Destination Gateway Flags\neth0 00000000 014012AC 0003\n"
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.subprocess.run", side_effect=FileNotFoundError), \
                patch("network_config.Path.read_text", return_value=routes):
            self.assertEqual(network_config.windows_host(), "172.18.64.1")

    def test_wsl_advertises_its_reachable_ip(self):
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.is_wsl", return_value=True), \
                patch("network_config.outbound_ip", return_value="172.18.73.238"):
            self.assertEqual(network_config.registration_address(
                "http://172.18.64.1:8761/eureka"
            ), ("172.18.73.238", "172.18.73.238"))

    def test_explicit_advertised_address_is_preserved(self):
        with patch.dict(os.environ, {
            "EUREKA_INSTANCE_HOST": "notification.example",
            "EUREKA_INSTANCE_IP": "192.168.1.10",
        }, clear=True):
            self.assertEqual(network_config.registration_address(
                "http://registry:8761/eureka"
            ), ("notification.example", "192.168.1.10"))

    def test_rabbitmq_is_opt_in_on_wsl(self):
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.is_wsl", return_value=True):
            self.assertFalse(network_config.rabbitmq_enabled())
            with patch.dict(os.environ, {"RABBITMQ_ENABLED": "true"}):
                self.assertTrue(network_config.rabbitmq_enabled())
            with patch.dict(os.environ, {"RABBITMQ_HOST": "127.0.0.1"}):
                self.assertTrue(network_config.rabbitmq_enabled())

    def test_native_rabbitmq_default_is_unchanged(self):
        with patch.dict(os.environ, {}, clear=True), \
                patch("network_config.is_wsl", return_value=False):
            self.assertTrue(network_config.rabbitmq_enabled())
