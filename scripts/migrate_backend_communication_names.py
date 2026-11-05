#!/usr/bin/env python3
"""One-time source migration: PRSkyblock backend messages are requests or notifications.

This deliberately changes Java class names and wire types without backwards compatibility.
Run on the existing PR #304 branch, not on main. Idempotent after the first run.
The three targeted notification->RPC conversions are completed in subsequent code commits.
"""
from __future__ import annotations

import re
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "src/main/java"
PREFIX = "com/planetrealms/skyblock"

# Disambiguate PRProtocol's similarly named messages and mark targeted RPCs.
EXCEPTIONS = {
    "ForwardEvent": "SkyblockForwardRequest",
    "ForwardPlanetLoadEvent": "BackendPlanetLoadRequest",
    "RemotePlanetShutdownEvent": "BackendPlanetShutdownNotification",
    "RemotePlanetInviteModificationEvent": "PlanetInviteModificationRequest",
    "RemotePlayerPrivateMessageAcknowledgeEvent": "PlayerPrivateMessageAcknowledgeRequest",
    "RemoteServerUpdateDataEvent": "ServerStateSnapshotRequest",
    "ForwardPlayerTradeRequestAcceptEvent": "PlayerTradeRequestAcceptRequest",
    "ForwardPlayerTradeRequestSendEvent": "PlayerTradeRequestSendRequest",
}

def new_name(old: str) -> str:
    if old in EXCEPTIONS:
        return EXCEPTIONS[old]
    if old.endswith("Event") and old.startswith("Remote"):
        return old[len("Remote"):-len("Event")] + "Notification"
    if old.endswith("Event") and old.startswith("Forward"):
        return old[len("Forward"):-len("Event")] + "Request"
    raise ValueError(f"Not a backend message: {old}")

def main() -> None:
    sources = sorted(JAVA_ROOT.rglob("*.java"))
    event_files = [p for p in sources if "/remote/event/" in p.as_posix()]
    if not event_files:
        print("Communication messages have already been renamed; no changes needed.")
        return

    names = {
        p.stem: new_name(p.stem)
        for p in event_files
        if p.stem.startswith(("Remote", "Forward")) and p.stem.endswith("Event")
    }
    if not names:
        print("No old event classes remain.")
        return

    # Only rename actual handler classes for messages being migrated.
    for path in sources:
        if "/remote/listener/" not in path.as_posix():
            continue
        old = path.stem
        if not old.endswith("Handler"):
            continue
        event_name = old[:-len("Handler")] + "Event"
        if event_name in names:
            names[old] = names[event_name] + "Handler"

    duplicated = [name for name, count in Counter(names.values()).items() if count > 1]
    if duplicated:
        raise RuntimeError(f"Duplicate renamed classes: {duplicated}")

    for path in sources:
        if path.stem not in names and path.stem not in names.values():
            continue
        if path.stem in names:
            target_name = names[path.stem]
            destination = path.with_name(target_name + ".java")
            if "/remote/event/" in destination.as_posix():
                destination = Path(destination.as_posix().replace("/remote/event/", "/remote/communication/"))
            if destination != path and destination.exists():
                raise RuntimeError(f"Destination already exists: {destination}")

    old_types = re.compile(r"\b(" + "|".join(map(re.escape, sorted(names, key=len, reverse=True))) + r")\b")
    updated = 0
    moved = 0
    for path in sources:
        text = path.read_text(encoding="utf-8")
        rewritten = old_types.sub(lambda match: names[match.group(1)], text)
        rewritten = rewritten.replace(".remote.event.", ".remote.communication.")
        if "/remote/event/" in path.as_posix():
            rewritten = rewritten.replace(".remote.event;", ".remote.communication;")

        destination = path
        if path.stem in names:
            destination = destination.with_name(names[path.stem] + ".java")
        if "/remote/event/" in destination.as_posix():
            destination = Path(destination.as_posix().replace("/remote/event/", "/remote/communication/"))

        if destination != path:
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_text(rewritten, encoding="utf-8")
            path.unlink()
            moved += 1
        elif rewritten != text:
            path.write_text(rewritten, encoding="utf-8")
            updated += 1

    remaining = []
    for path in JAVA_ROOT.rglob("*.java"):
        code = path.read_text(encoding="utf-8")
        if old_types.search(code) or ".remote.event." in code:
            remaining.append(str(path.relative_to(ROOT)))
    if remaining:
        raise RuntimeError("Legacy imports/classes remain in: " + ", ".join(remaining[:25]))

    print(f"Renamed {len(names)} Java classes; moved {moved} files; updated {updated} other Java files")
    print("Next: convert the three directed messages to real RPC requests and handlers.")
    print("A Java 25 build and RabbitMQ integration tests are still mandatory.")

if __name__ == "__main__":
    main()
