---
name: Azura Maven build conventions
description: Maven and toolchain conventions for the Azura multi-module build.
applyTo: "**/pom.xml"
---

- Preserve the existing module names and Maven parent relationships unless the task explicitly changes the project structure.
- `azura-server` and `Azura-Client` target Java 8; `azura-runelite` targets Java 11. Keep compiler and toolchain changes module-scoped.
- Use the narrowest Maven module for validation. Do not start the server, client, or bot as a substitute for compilation.
- Treat system-scoped local JARs and their paths as build-environment constraints. Do not replace them with guessed dependencies without checking compatibility.
- Avoid changing plugin versions or dependency versions as incidental cleanup; dependency changes can affect legacy protocol and client behavior.
- Keep generated output under `target/` out of source edits and review diffs for accidental generated-file changes.