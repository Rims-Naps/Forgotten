# Development Context

## Toolchains

- Root build: Maven multi-module project.
- `azura-server`: Java 8, Zulu 8 toolchain, Kotlin Maven plugin also configured.
- `Azura-Client`: Java 8, Zulu 8 toolchain.
- `azura-runelite`: Java 11, Zulu 11 toolchain.
- `azura-discord-bot`: Node.js 16 or newer with npm.

## Common Commands

Run commands from the repository root unless the command specifies a module. Use Windows batch syntax for the checked-in `.bat` entry points. Maven commands may require the configured Zulu toolchain.

```text
mvn -pl azura-server compile -DskipTests
mvn -pl Azura-Client compile -DskipTests
mvn -pl azura-runelite compile -DskipTests
cd azura-discord-bot; npm install
cd azura-discord-bot; npm start
```

The batch files are operational entry points:

- `start.bat` starts the bot, server, and client in separate processes.
- `azura-server/server.bat` starts the server from the server module directory.
- `Azura-Client/run.bat` starts the client.

Do not run these automatically during code assistance. Starting the full stack has side effects and may touch live or persistent data.

## Validation Scope

- Prefer compile, lint, syntax, or a focused test for the touched module over a full-stack launch.
- Use `-DskipTests` only when the user requests compilation without tests; do not treat compilation as behavioral verification.
- Do not delete, regenerate, or overwrite `target/`, save files, cache data, obfuscated artifacts, or player data as part of routine validation.
- If dependencies, toolchains, databases, ports, or secrets are unavailable, report the limitation instead of inventing a successful result.

## Working Directory Rule

The server normally runs with `azura-server` as its current directory. Server runtime files should therefore be placed under `azura-server/data`, and code should not assume the repository root is the current directory. When supporting alternate launch modes, resolve paths deliberately and document the fallback.

## Change Checklist

1. Identify the owning module and nearest implementation/call site.
2. Check whether the behavior crosses server/client/bot or persistence boundaries.
3. Make the smallest compatible change.
4. Protect login, save, reward, and network paths from malformed or missing data.
5. Run focused validation for the touched module when authorized.
6. Review the diff for generated files, secrets, accidental data changes, and unrelated formatting.

## Runtime Path Checklist

- Confirm the process current working directory before diagnosing a missing file.
- Prefer module-relative paths or an explicit configurable root over machine-specific absolute paths.
- Check both the source location and the runtime/deployment location when a data file is packaged or copied.
