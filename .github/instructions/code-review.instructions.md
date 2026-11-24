---
name: Azura code review guidance
description: Review guidance for finding regressions and risks in Azura source changes.
applyTo: "**/*.java,**/*.js,**/*.json,**/*.xml"
---

- Lead with concrete bugs, behavioral regressions, data-loss risks, security issues, and missing focused validation.
- Trace login, save, reward, banking, authentication, packet, and WebSocket changes through their callers and consumers.
- Check nullability, malformed input, numeric bounds, duplicate state, resource cleanup, thread ownership, and runtime working-directory assumptions.
- Treat compatibility-sensitive IDs, command names, packet fields, JSON keys, save formats, and local dependency paths as contracts.
- Distinguish pre-existing findings from regressions introduced by the change.
- Keep review findings concise, ordered by severity, and grounded in an existing file and relevant code location.