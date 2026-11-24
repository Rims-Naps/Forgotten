---
name: Azura Discord bot conventions
description: Conventions for the Node.js Discord and WebSocket integration.
applyTo: "azura-discord-bot/**/*.js"
---

- Keep the bot compatible with Node.js 16 or newer and the existing npm dependencies.
- Preserve the WebSocket message contract shared with `azura-server`.
- Keep Discord tokens, WebSocket secrets, channel IDs, and credentials in environment variables or ignored local configuration.
- Validate inbound WebSocket and Discord payloads before using fields or forwarding messages.
- Handle reconnects, malformed messages, and unavailable Discord services without crashing the process.
- Keep connection lifecycle, message translation, command registration, and service logic in their existing directories.
- Avoid blocking work in event handlers; handle asynchronous failures explicitly and prevent duplicate reconnect timers or listeners.
- Follow the existing command factory, event, service, and utility structure before introducing new abstractions.
- Use the existing Winston logging setup and do not log secrets or unnecessary personal data.
