import atexit
import threading
import requests
from network_config import registration_address


class EurekaClient:
    """Lightweight Eureka REST client for registering a Python service with Eureka Server."""

    def __init__(
        self,
        app_name: str,
        port: int,
        eureka_url: str = "http://localhost:8761/eureka",
        host_name: str | None = None,
        ip_address: str | None = None,
        heartbeat_interval: int = 30,
        fallback_eureka_urls: list[str] | None = None,
    ):
        self.app_name = app_name.upper()
        self.vip_address = app_name.lower()
        self.port = port
        self.eureka_url = eureka_url.rstrip("/")
        self._host_override = host_name
        self._ip_override = ip_address
        self._candidate_urls = list(dict.fromkeys(
            [self.eureka_url] + [url.rstrip("/") for url in (fallback_eureka_urls or [])]
        ))
        self._session = requests.Session()
        # Local registry requests should not be routed through shell proxy settings.
        self._session.trust_env = False
        self._set_registration_address()
        self.heartbeat_interval = heartbeat_interval
        self._stop_event = threading.Event()
        self._registered = False
        self._thread: threading.Thread | None = None

    def _set_registration_address(self) -> None:
        self.host_name, self.ip_address = registration_address(
            self.eureka_url, self._host_override, self._ip_override,
        )
        self.instance_id = f"{self.host_name}:{self.vip_address}:{self.port}"

    def _build_payload(self) -> dict:
        base_url = f"http://{self.host_name}:{self.port}"
        return {
            "instance": {
                "instanceId": self.instance_id,
                "hostName": self.host_name,
                "app": self.app_name,
                "ipAddr": self.ip_address,
                "status": "UP",
                "overriddenStatus": "UNKNOWN",
                "port": {"$": self.port, "@enabled": "true"},
                "securePort": {"$": 443, "@enabled": "false"},
                "countryId": 1,
                "dataCenterInfo": {
                    "@class": "com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo",
                    "name": "MyOwn",
                },
                "leaseInfo": {
                    "renewalIntervalInSecs": self.heartbeat_interval,
                    "durationInSecs": self.heartbeat_interval * 3,
                },
                "homePageUrl": f"{base_url}/apidocs/",
                "statusPageUrl": f"{base_url}/info",
                "healthCheckUrl": f"{base_url}/health",
                "vipAddress": self.vip_address,
                "secureVipAddress": self.vip_address,
                "isCoordinatingDiscoveryServer": "false",
                "metadata": {"management.port": str(self.port)},
            }
        }

    def register(self) -> bool:
        for candidate in self._candidate_urls:
            self.eureka_url = candidate
            self._set_registration_address()
            url = f"{self.eureka_url}/apps/{self.app_name}"
            try:
                resp = self._session.post(
                    url,
                    json=self._build_payload(),
                    headers={"Content-Type": "application/json", "Accept": "application/json"},
                    timeout=5,
                )
                if resp.status_code in (200, 204):
                    self._registered = True
                    print(f"[Eureka] Registered {self.app_name} ({self.instance_id}) at {self.eureka_url}")
                    return True
                print(f"[Eureka] Registration returned status {resp.status_code}: {resp.text}")
            except requests.RequestException as exc:
                print(f"[Eureka] Could not register with {self.eureka_url}: {exc}")
        return False

    def send_heartbeat(self) -> bool:
        url = f"{self.eureka_url}/apps/{self.app_name}/{self.instance_id}"
        try:
            resp = self._session.put(url, timeout=5)
            if resp.status_code == 200:
                return True
            self._registered = False
        except requests.RequestException as exc:
            self._registered = False
            print(f"[Eureka] Heartbeat failed: {exc}")
        return False

    def deregister(self) -> None:
        self._stop_event.set()
        if not self._registered:
            return
        url = f"{self.eureka_url}/apps/{self.app_name}/{self.instance_id}"
        try:
            self._session.delete(url, timeout=5)
            print(f"[Eureka] Deregistered {self.instance_id}")
        except requests.RequestException:
            pass
        finally:
            self._registered = False

    def _run_loop(self) -> None:
        while not self._stop_event.is_set():
            if not self._registered:
                ok = self.register()
                wait_seconds = self.heartbeat_interval if ok else 10
            else:
                self.send_heartbeat()
                wait_seconds = self.heartbeat_interval
            self._stop_event.wait(wait_seconds)

    def start(self) -> None:
        if self._thread and self._thread.is_alive():
            return
        self._thread = threading.Thread(target=self._run_loop, daemon=True, name="eureka-heartbeat")
        self._thread.start()
        atexit.register(self.deregister)
