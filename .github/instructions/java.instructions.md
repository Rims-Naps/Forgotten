---
name: Azura Java conventions
description: Java conventions for the Azura server, client, and RuneLite modules.
applyTo: "**/*.java"
---

- Match the existing Java style in the file, including indentation and brace placement.
- Respect module toolchains: server and desktop client code must remain Java 8 compatible; RuneLite code is configured for Java 11.
- Use Java 8 APIs in `azura-server` and `Azura-Client`; do not copy Java 11+ syntax or library APIs into those modules.
- Keep game logic in the owning subsystem and avoid putting server state in client code.
- Treat packet IDs, interface IDs, item IDs, NPC IDs, command strings, save formats, and serialized JSON keys as compatibility contracts.
- Use try-with-resources for files and validate deserialized data before mutating player or world state.
- Match existing Lombok usage and avoid adding broad annotations such as `@Data` when explicit accessors or narrower annotations are sufficient.
- Prefer the project logger over `System.out` and `printStackTrace()` in new production code.
- Use the project's existing logging facilities for recoverable operational errors. Never log credentials or secrets.
- Avoid changing obfuscated/decompiled client code beyond the smallest required region; compare nearby implementations before renaming or reformatting.
- Prefer focused changes and preserve public APIs unless the task requires a contract change.
