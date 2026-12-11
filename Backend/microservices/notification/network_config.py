"""Network defaults for a WSL service talking to Windows-hosted infrastructure."""

import ipaddress
import os
import platform
import socket
import struct
import subprocess
from pathlib import Path
from urllib.parse import urlparse


def is_wsl() -> bool:
    return bool(os.getenv("WSL_DISTRO_NAME")) or "microsoft" in platform.release().lower()


def gateway_from_routes(text: str) -> str | None:
    for line in text.splitlines()[1:]:
        fields = line.split()
        if len(fields) < 4 or fields[1] != "00000000":
            continue
        try:
            if int(fields[3], 16) & 2 and int(fields[2], 16):
                return socket.inet_ntoa(struct.pack("<I", int(fields[2], 16)))
        except (ValueError, struct.error):
            continue
    return None


def windows_host() -> str | None:
    override = os.getenv("WSL_WINDOWS_HOST")
    if override:
        return override
    try:
        result = subprocess.run(
            ["ip", "-4", "route", "show", "default"],
            capture_output=True, text=True, timeout=2, check=False,
        )
        fields = result.stdout.split()
        if "via" in fields:
            host = fields[fields.index("via") + 1]
            return str(ipaddress.IPv4Address(host))
    except (OSError, ValueError, IndexError, subprocess.TimeoutExpired):
        pass
    try:
        return gateway_from_routes(Path("/proc/net/route").read_text())
    except OSError:
        return None


def eureka_urls() -> list[str]:
    explicit = os.getenv("EUREKA_SERVER_URL") or os.getenv("EUREKA_URI")
    if explicit:
        return [explicit.rstrip("/")]
    urls = ["http://localhost:8761/eureka"]
    if is_wsl():
        host = windows_host()
        if host:
            urls.append(f"http://{host}:8761/eureka")
    return list(dict.fromkeys(urls))


def outbound_ip(peer: str) -> str:
    try:
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as connection:
            # UDP connect chooses the local interface without sending a packet.
            connection.connect((peer, 8761))
            return connection.getsockname()[0]
    except OSError:
        try:
            return socket.gethostbyname(socket.gethostname())
        except OSError:
            return "127.0.0.1"


def registration_address(
    registry_url: str, host_override: str | None = None, ip_override: str | None = None
) -> tuple[str, str]:
    peer = urlparse(registry_url).hostname or "localhost"
    detected_ip = ip_override or os.getenv("EUREKA_INSTANCE_IP") or outbound_ip(peer)
    host = host_override or os.getenv("EUREKA_INSTANCE_HOST")
    if not host:
        # A Windows gateway must reach this WSL process, rather than its own localhost.
        host = detected_ip if is_wsl() and peer not in ("localhost", "127.0.0.1", "::1") else "localhost"
    return host, detected_ip


def rabbitmq_enabled() -> bool:
    explicit = os.getenv("RABBITMQ_ENABLED")
    if explicit is not None:
        return explicit.lower() == "true"
    return not is_wsl() or bool(os.getenv("RABBITMQ_HOST"))


def rabbitmq_host() -> str:
    return os.getenv("RABBITMQ_HOST") or (windows_host() if is_wsl() else None) or "localhost"
