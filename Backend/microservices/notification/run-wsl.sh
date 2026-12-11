#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
export SERVER_PORT="${SERVER_PORT:-8087}"
export FLASK_DEBUG="${FLASK_DEBUG:-false}"
if command -v poetry >/dev/null 2>&1; then
    exec poetry run python app.py
elif [[ -x .venv/bin/python ]]; then
    exec .venv/bin/python app.py
else
    exec python3 app.py
fi
