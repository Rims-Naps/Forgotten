# Architecture Context

## Runtime Components

```text
Azura-Client (Java 8) <-> azura-server (Java 8)
                                         |
                                         +-> azura-runelite (Java 11 integration/launcher)
                                         +-> azura-discord-bot (Node.js WebSocket bridge)
                                         +-> MySQL and file-backed data
```

## Modules

### azura-server

The authoritative game process. It owns login/session handling, players, world ticking, combat, NPCs, items, shops, donations, commands, persistence, and server-to-bot messaging. The main class is `com.ruse.GameServer`. The normal server working directory is `azura-server`; relative runtime paths such as `./data` resolve there.

Important areas:

- `src/main/java/com/ruse/world`: world, entities, players, and game loop.
- `src/main/java/com/ruse/net`: packet and network handling.
- `src/main/java/com/ruse/donation`: donation campaigns and rewards.
- `src/main/java/com/ruse/world/content`: gameplay systems and commands.
- `data/`: runtime definitions, campaigns, saves, punishments, and other server-owned files.

### Azura-Client

The desktop Java client. Client interfaces, cache/media definitions, packets, and client-side rendering live under `Azura-Client/src/main/java`. It targets Java 8 and is launched separately from the server.

### azura-runelite

A RuneLite-based client integration depending on `Azura-Client`. It is configured for Java 11 and has its own launcher packaging.

### azura-discord-bot

A Node.js process using `discord.js`, `ws`, `dotenv`, and Winston. It receives WebSocket messages from the Java server, relays game chat/events to Discord, and sends Discord messages back to the server. The entry point is `src/index.js`. Configuration and credentials belong in environment variables or ignored local files.

## Data and Protocol Boundaries

- Java server and client packet/interface IDs are compatibility-sensitive.
- JSON files under server `data/` are runtime contracts. Preserve the expected key names and types.
- Donation reward files are month-keyed maps whose values contain `maxThreshold` and an `items` array of `{id, amount}` objects.
- The Java server to Discord bridge is a WebSocket protocol. Preserve message type, channel, username, and authentication fields when changing either side.
- Player save and punishment files are persistent state. Make migrations explicit and backward-compatible.

## Ownership Rules

- Put authoritative gameplay, login, persistence, rewards, and server packet behavior in `azura-server`.
- Put presentation, client packet consumption, interfaces, and client rendering in `Azura-Client`.
- Put RuneLite-specific integration in `azura-runelite`; do not duplicate server gameplay there.
- Put Discord transport and Discord-specific commands in `azura-discord-bot`; keep game-domain decisions on the server.
- Treat `target/`, compiled classes, shaded JARs, obfuscation output, saves, and live runtime files as outputs or state, not implementation sources.

## Change Tracing

For cross-module behavior, trace the complete path before editing: entry point -> owning handler/service -> state mutation -> persistence or outbound packet -> receiving component. Preserve the contract at each boundary and change both sides only when required.
