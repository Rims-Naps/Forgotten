---
name: Azura runtime data conventions
description: Conventions for JSON and other runtime data files used by the game server.
applyTo: "**/*.json"
---

- Treat JSON files as schemas consumed by code, not free-form documentation.
- Preserve exact property names, capitalization, nesting, and value types expected by the loader.
- Validate IDs, amounts, thresholds, dates, and required arrays against the nearest Java or JavaScript consumer.
- Keep server runtime data under `azura-server/data` unless the consuming code explicitly documents another location.
- Resolve relative-path behavior from the actual launch directory; a file existing in the workspace root may still be invisible to a server launched from a module directory.
- Preserve backward compatibility when editing save or persistent data. Do not silently change schema, IDs, reward amounts, or player-facing values.
- Do not commit credentials, tokens, private player data, or generated runtime output.
- Make small data changes and preserve formatting used by neighboring files.
