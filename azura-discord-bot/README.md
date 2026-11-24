# Azura Discord Bot

The bot relays game events and chat between Azura and Discord, and accepts Discord-side commands over a WebSocket connection.

## Setup

Requires Node.js 16 or newer and npm. Create an application and bot in the Discord Developer Portal, invite it to your test server with the `bot` and `applications.commands` scopes, and enable the **Message Content Intent**. Copy `.env.example` to `.env` and fill in:

- `DISCORD_TOKEN`: the bot token from the Developer Portal. Keep it private.
- `CLIENT_ID`: the application ID.
- `WS_PORT`: WebSocket port; use `8080` unless you have changed the server configuration.
- `WS_SECRET_KEY`: a private shared secret. The game server must use the same value.
- `LOG_LEVEL`: optional logging level (`debug`, `info`, `warn`, or `error`).

Set the channel IDs for your Discord server in `src/config/channels.json`; the checked-in IDs are not a substitute for your own channels. Do not commit `.env`.

From this directory, install and run:

```sh
npm install
npm start
```

Use `npm run dev` during development for automatic restarts. Start the bot before the game server so the server can connect to its WebSocket listener. The bot deploys its commands to the first Discord server it can see when it becomes ready, so make sure it has joined your test server.

## Files

- `src/index.js` starts the Discord client, command/event handlers, and WebSocket service.
- `src/commands/` and `src/events/` contain Discord commands and event handling.
- `src/services/websocket.js` authenticates the game-server connection and routes messages.
- `src/config/channels.json` maps game event types to your Discord channel IDs; `constants.js` maps event names.
- `.env.example` lists required local settings; `package.json` defines `npm start` and `npm run dev` and the Node dependencies.