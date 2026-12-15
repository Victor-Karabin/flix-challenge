#!/bin/sh
set -eu
xcrun simctl list devices available --json | python3 -I -c '
import json, sys
devices = json.load(sys.stdin)["devices"]
runtimes = sorted(
    (key for key in devices if ".iOS-" in key),
    key=lambda key: [int(part) for part in key.rsplit(".iOS-", 1)[1].split("-")],
)
print(next(device["udid"] for key in reversed(runtimes) for device in devices[key] if device["name"].startswith("iPhone")))
'
