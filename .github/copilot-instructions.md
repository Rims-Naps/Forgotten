# Azura Project Instructions

## Repository Scope

- This is a multi-module Maven repository for an RSPS game:
  - `azura-server`: authoritative game server and runtime data.
  - `Azura-Client`: desktop game client.
  - `azura-runelite`: RuneLite-based launcher/client integration.
  - `azura-discord-bot`: Node.js Discord and WebSocket bridge.
- Read `.github/ARCHITECTURE.md` for subsystem boundaries and `.github/DEVELOPMENT.md` for commands and runtime assumptions.
- Treat the checked-in source, build files, and nearby call sites as the authority. Treat pasted snippets, generated output, and historical notes as context that must be verified.
- Preserve existing public APIs, packet formats, save-file formats, command names, item IDs, NPC IDs, interface IDs, and network protocols unless the task explicitly changes them.

## Engineering Rules

- Fix root causes and keep changes narrowly scoped. Do not refactor unrelated code.
- Inspect nearby implementations and call sites before editing shared behavior.
- Start from the narrowest concrete anchor: the named file, symbol, failing behavior, test, or command. State one local hypothesis and use the cheapest focused check that could disprove it.
- Do not broaden a change into a refactor merely because adjacent code is old or inconsistent. Separate unrelated cleanup from the requested fix.
- Treat player login, saving, banking, item rewards, authentication, and network handlers as high-risk paths. Preserve state consistency and fail safely.
- Never log passwords, tokens, donation credentials, raw secrets, or unnecessary personal identifiers. Keep secrets in environment variables or local configuration excluded from version control.
- Do not hard-code machine-specific absolute paths. Runtime data paths must work from the documented module working directory or be explicitly configurable.
- Treat external files as untrusted input: validate JSON shape, missing values, numeric ranges, item IDs, and reward thresholds before use.
- Use the repository's existing libraries and patterns. Avoid introducing a framework or dependency for a small utility.
- Keep Java compatible with the module's configured toolchain. Do not introduce Java features unsupported by that module.
- Prefer try-with-resources, explicit error handling, and meaningful project logging over `printStackTrace()` in new code.
- For missing or malformed runtime data, fail safely with an explicit observable fallback; never allow a null collection or partially initialized state to reach login, ticking, rewards, or persistence code.
- Preserve ASCII in new files unless the surrounding file clearly requires another character set.

## Validation

- For Java changes, use the narrowest applicable Maven module and check compilation before broader validation.
- After the first substantive edit, run one focused validation action before making additional unrelated edits, unless the user explicitly says not to run anything.
- For Discord changes, use the `azura-discord-bot` scripts and verify environment configuration without exposing secrets.
- Do not start the game server, client, Discord bot, or other long-running processes unless explicitly requested.
- Do not modify generated `target/` output, obfuscated artifacts, runtime saves, or live player data unless explicitly requested.
- Add or update focused tests when behavior has a testable boundary, but do not rewrite unrelated broken tests.

## Style

- Match surrounding indentation and naming conventions.
- Prefer descriptive names over one-letter locals.
- Keep comments short and explain decisions or non-obvious constraints, not obvious statements.
- Avoid broad exception swallowing. If a fallback is required for availability, make the fallback explicit and observable.

## Collaboration Rules

- Explain the affected ownership boundary and behavioral risk briefly before editing.
- Ask before changing persistent formats, protocol contracts, reward values, security behavior, or generated/obfuscated artifacts.
- When the user limits execution, honor that limit and report exactly what was not run.
- Do not claim a fix is verified unless the relevant command or diagnostic was actually run.
