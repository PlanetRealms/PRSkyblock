#!/usr/bin/env python3
"""Static consistency check for PRSkyblock's typed backend communications.

Requires only Python. This does NOT replace Gradle Java 25 compilation or RabbitMQ tests.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src/main/java"
JAVA = list(SRC.rglob("*.java"))
errors: list[str] = []
warnings: list[str] = []
request_handlers = 0
notification_handlers = 0
direct_send_calls = 0
internal_imports = 0

for path in JAVA:
    code = path.read_text(encoding="utf-8")
    relative = path.relative_to(ROOT).as_posix()

    if "/remote/event/" in relative:
        errors.append(f"{relative}: obsolete remote/event package")

    if re.search(r"\b(?:Remote|Forward)\w+Event\b", code):
        names = sorted(set(re.findall(r"\b(?:Remote|Forward)\w+Event\b", code)))
        # Refers to local Bukkit events or a stale comment? Distinguish from broken imports.
        for name in names:
            if "/remote/communication/" in relative or "import com.planetrealms.skyblock." in code and re.search(
                r"(?m)^import com\.planetrealms\.skyblock\.[\w.]*\.remote\.[\w.]*\." + name + r";", code
            ):
                errors.append(f"{relative}: legacy communication class {name}")

    if ".remote.event." in code:
        errors.append(f"{relative}: obsolete remote.event import")

    for match in re.finditer(r"(?m)^import (static )?(com\.planetrealms\.skyblock\.[\w.]+)\s*;", code):
        if match.group(1):
            continue
        internal_imports += 1
        fqcn = match.group(2)
        classpath = fqcn.replace(".", "/")
        target = SRC / classpath
        if not target.with_suffix(".java").exists():
            # Nested Java classes are valid imports. Identify these, but don't reject.
            prefix = target
            while prefix != SRC and not prefix.with_suffix(".java").exists():
                prefix = prefix.parent
            if not prefix.with_suffix(".java").exists():
                warnings.append(f"{relative}: internal import may be missing: {fqcn}")

    for name in re.findall(r"@PRNotificationListener\(\s*(\w+)\.class\s*\)", code):
        notification_handlers += 1
        if name.endswith("Request"):
            errors.append(f"{relative}: notification handler incorrectly handles request {name}")

    for name in re.findall(r"@PRRequestListener\(\s*(\w+)\.class\s*\)", code):
        request_handlers += 1
        if name.endswith("Notification"):
            errors.append(f"{relative}: RPC handler incorrectly handles notification {name}")

    if re.search(r"\b(?:communicator|eventBus)\.send\s*\(|\bgetCommunicator\(\)\.send\s*\(", code):
        direct_send_calls += 1
        errors.append(f"{relative}: unacknowledged directed backend send(...) remains")

    if re.search(r"\bgetCommunicator\(\)\.post\s*\(", code):
        errors.append(f"{relative}: obsolete communicator post(...) remains")


    if re.search(r"\\bgetRemoteEventBus\\s*\\(", code):
        errors.append(f"{relative}: obsolete remote event bus access remains")

    # Unqualified communicator calls require an actual field/local declaration;
    # syntax-only Java parsing cannot catch an undefined identifier.
    if re.search(r"(?<![.\\w])communicator\\.(?:broadcast|forward|notifyProxy|post|send)\\s*\\(", code):
        if not re.search(r"\\b(?:BackendCommunicator|ProxyCommunicator|var)\\s+communicator\\b", code):
            errors.append(f"{relative}: unqualified communicator call without a local/field declaration")

print(f"Audited {len(JAVA)} Java files, {internal_imports} internal imports")
print(f"Found {request_handlers} typed request handlers and {notification_handlers} notification handlers")
print(f"Directed send(...) calls: {direct_send_calls}")
print(f"Potentially stale internal imports: {len(warnings)}")
for warning in warnings[:45]:
    print("WARNING:", warning)
if len(warnings) > 45:
    print("... additional warnings omitted:", len(warnings) - 45)

for error in errors:
    print("ERROR:", error)
if errors:
    print(f"FAIL: {len(errors)} communication migration inconsistencies")
    sys.exit(1)
print("PASS: Source-level communication migration checks; Java compilation still required")
