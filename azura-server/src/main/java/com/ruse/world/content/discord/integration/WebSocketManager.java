package com.ruse.world.content.discord.integration;

import com.ruse.engine.task.TaskManager;
import com.ruse.engine.task.impl.PlayerDeathTask;
import com.ruse.model.Position;
import com.ruse.model.definitions.ItemDefinition;
import com.ruse.util.Misc;
import com.ruse.world.World;
import com.ruse.world.content.clan.ClanChatManager;
import com.ruse.world.content.discord.constants.Channels;
import com.ruse.world.content.discord.handler.DiscordManager;
import com.ruse.world.content.transportation.TeleportHandler;
import com.ruse.world.content.transportation.TeleportType;
import com.ruse.world.entity.impl.player.Player;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the WebSocket connection to the Node.js Discord bot.
 *
 * ARCHITECTURE:
 *   Node.js Discord Bot  <-->  WebSocket (port 8080)  <-->  Java Game Server
 *
 * This class is the ONLY place that handles WebSocket I/O.
 * JDA is NOT used here — Node.js owns the Discord connection.
 * Java executes game actions and sends results back to Node.js via WebSocket.
 *
 * Message flow for slash commands:
 *   1. User runs slash command in Discord
 *   2. Node.js receives interaction, sends WS message to Java
 *   3. Java executes game action
 *   4. Java sends result WS message back to Node.js with a Discord channel ID
 *   5. Node.js posts the result to that Discord channel
 *
 * Message flow for game events (logins, drops, chat, etc.):
 *   1. Java game code calls DiscordManager.sendMessage(text, channelId)
 *   2. This class sends a WS message to Node.js with the channel ID + text
 *   3. Node.js posts it to the correct Discord channel
 */
public class WebSocketManager {

    private static volatile WebSocketClient discordClient;

    private static final String WS_URL      = "ws://localhost:8080";
    private static final String SECRET_KEY  = System.getenv("WS_SECRET_KEY");

    // -----------------------------------------------------------------------
    // Rate limiting
    // -----------------------------------------------------------------------
    private static final int  MESSAGES_PER_SECOND  = 5;
    private static final long RATE_LIMIT_INTERVAL  = 1000L;

    /** Outbound queue. Bounded so a missing bot can never cause unbounded memory growth. */
    private static final int  MAX_QUEUED_MESSAGES = 500;
    private static final Queue<JSONObject> messageQueue = new LinkedBlockingQueue<>(MAX_QUEUED_MESSAGES);
    private static final AtomicInteger droppedMessages = new AtomicInteger();
    private static final long NOT_OPEN_WARNING_INTERVAL = 60_000L;
    private static volatile long lastNotOpenWarning = 0L;
    /** Daemon thread: the bridge must never keep the JVM alive. Not started until initialize() runs. */
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1, r -> {
        Thread t = new Thread(r, "DiscordWebSocket");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicBoolean schedulerStarted = new AtomicBoolean();
    private static final BlockingQueue<Boolean> rateLimitSemaphore =
            new ArrayBlockingQueue<>(MESSAGES_PER_SECOND);

    // -----------------------------------------------------------------------
    // Reconnection
    // -----------------------------------------------------------------------
    /** Exponential backoff: 2s, 4s, 8s, 16s, 32s, then 60s forever (so a bot started later still connects). */
    private static final long RECONNECT_DELAY     = 2000L;
    private static final long MAX_RECONNECT_DELAY = 60_000L;
    private static final AtomicInteger reconnectAttempts = new AtomicInteger();
    private static final AtomicBoolean reconnectScheduled = new AtomicBoolean();
    private static volatile boolean connected;     // true only after onOpen
    private static volatile boolean outageLogged;  // one concise line per outage
    private static volatile boolean shuttingDown;

    static {
        // Fill rate-limit semaphore
        for (int i = 0; i < MESSAGES_PER_SECOND; i++) {
            rateLimitSemaphore.offer(true);
        }
        // The message processor is started from initialize(), never at class load.

        System.out.println("[Discord] WebSocketManager static initializer complete.");
        System.out.println("[Discord] NOTE: JDA is NOT used here. Node.js owns the Discord connection.");
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    /**
     * Connect to the Node.js WebSocket server.
     * Call this once on server startup (e.g. from DiscordManager.initialize()).
     */
    public static void initialize() {
        if (!DiscordManager.isEnabled()) return;
        if (SECRET_KEY == null || SECRET_KEY.trim().isEmpty()) {
            throw new IllegalStateException("Discord is enabled but WS_SECRET_KEY is not configured");
        }
        if (schedulerStarted.compareAndSet(false, true)) {
            scheduler.scheduleAtFixedRate(
                WebSocketManager::processMessageQueue, 0, 100, TimeUnit.MILLISECONDS);
        }
        connect();
    }

    /** Creates a fresh client and starts an asynchronous connection attempt. */
    private static void connect() {
        try {
            if (reconnectAttempts.get() == 0) {
                System.out.println("[Discord] Initializing WebSocket client -> " + WS_URL);
            }
            discordClient = new WebSocketClient(new URI(WS_URL + "?key=" + URLEncoder.encode(SECRET_KEY, "UTF-8"))) {

                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    if (this != discordClient) return;
                    System.out.println("[Discord] OK - WebSocket connected to Node.js bot successfully.");
                    reconnectAttempts.set(0);
                    connected = true;
                    outageLogged = false;
                }

                @Override
                public void onMessage(String rawMessage) {
                    System.out.println("[Discord] Received raw message: " + rawMessage);
                    try {
                        JSONObject data = new JSONObject(rawMessage);
                        String type = data.optString("type", "");
                        System.out.println("[Discord] Message type: '" + type + "'");
                        handleIncomingMessage(type, data);
                    } catch (Exception e) {
                        System.out.println("[Discord] ERROR parsing incoming message: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    if (this != discordClient) return; // stale client, ignore
                    if (connected) { // only report real disconnects, not failed connection attempts
                        connected = false;
                        System.out.println("[Discord] WebSocket disconnected."
                            + " Code=" + code + " Reason='" + reason + "' Remote=" + remote);
                    }
                    scheduleReconnect();
                }

                @Override
                public void onError(Exception ex) {
                    if (this != discordClient) return;
                    if (ex instanceof java.net.ConnectException) {
                        // Bot not running: expected. One line per outage, no stack trace.
                        if (!outageLogged) {
                            outageLogged = true;
                            System.out.println("[Discord] Bot not reachable at " + WS_URL
                                + " (" + ex.getMessage() + "). Retrying with backoff; up to "
                                + MAX_QUEUED_MESSAGES + " outbound messages will be queued.");
                        }
                        return;
                    }
                    System.out.println("[Discord] WebSocket error: " + ex.getMessage());
                    ex.printStackTrace();
                }
            };

            if (reconnectAttempts.get() == 0) {
                System.out.println("[Discord] Connecting to WebSocket server...");
            }
            discordClient.connect();

        } catch (Exception e) {
            System.out.println("[Discord] FATAL: Could not initialize WebSocket: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send a message to a Discord channel via Node.js bot.
     *
     * @param discordChannelId  Numeric Discord channel snowflake ID as a String
     *                          (e.g. "1475675704665440369").
     *                          Do NOT pass a channel name like "admin_commands" —
     *                          Node.js expects a snowflake for channels.cache.get().
     * @param content           The text to post in that channel.
     */
    public static void sendToDiscord(String discordChannelId, String content) {
        if (!DiscordManager.isEnabled()) return;
        System.out.println("[Discord] Queueing message to channel " + discordChannelId
            + " → " + content);
        try {
            JSONObject message = new JSONObject();
            message.put("type",     "message");
            message.put("channel",  discordChannelId);
            message.put("message",  content);
            message.put("username", "Server");

            enqueue(message);
            processMessageQueue();
        } catch (Exception e) {
            System.out.println("[Discord] ERROR queueing message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gracefully shut down the WebSocket connection and all background threads.
     */
    public static void shutdown() {
        shuttingDown = true;
        System.out.println("[Discord] Shutting down WebSocketManager...");
        try {
            flushQueue(2000L);                 // best effort: deliver pending logout messages
            WebSocketClient client = discordClient;
            if (client != null) client.close();
            scheduler.shutdownNow();           // also cancels any pending reconnect
            System.out.println("[Discord] WebSocketManager shut down cleanly.");
        } catch (Exception e) {
            System.out.println("[Discord] Error during shutdown: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------------------------------------------
    // Incoming message routing
    // -----------------------------------------------------------------------

    /**
     * Central router for every message received from Node.js.
     * Each case extracts the relevant fields and hands off to an execute method.
     */
    private static void handleIncomingMessage(String type, JSONObject data) {
        switch (type) {

            // ------------------------------------------------------------------
            // Game-event relay: Node.js → Java (Discord user typed in a channel)
            // ------------------------------------------------------------------
            case "message":
            case "global_message":
            case "channel_message":
                System.out.println("[Discord] Relaying chat message from Discord to game.");
                handleChatRelay(data);
                break;

            // ------------------------------------------------------------------
            // Kill
            // ------------------------------------------------------------------
            case "kill": {
                // FIX (BUG 2): Node.js KillCommand sends field "username", not "playername"
                String playerName = data.optString("username", "");
                String channel    = data.optString("channel",  "");
                System.out.println("[Discord] Received kill command. Player='" + playerName
                    + "' ResponseChannel='" + channel + "'");
                executeKill(playerName, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Announce
            // ------------------------------------------------------------------
            case "announce": {
                // FIX (BUG 4): was never handled before
                String message = data.optString("message",  "");
                String author  = data.optString("username", "Discord");
                String channel = data.optString("channel",  String.valueOf(Channels.ADMIN_COMMANDS));
                System.out.println("[Discord] Received announce command from '" + author
                    + "'. Message='" + message + "' ResponseChannel='" + channel + "'");
                executeAnnounce(message, author, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Broadcast (same effect as announce but distinct type from Node.js)
            // ------------------------------------------------------------------
            case "broadcast": {
                // FIX (BUG 4): was never handled before
                String message = data.optString("message",  "");
                String author  = data.optString("username", "Discord");
                String channel = data.optString("channel",  String.valueOf(Channels.ADMIN_COMMANDS));
                System.out.println("[Discord] Received broadcast command from '" + author
                    + "'. Message='" + message + "'");
                executeAnnounce(message, author, channel);   // same game logic
                break;
            }

            // ------------------------------------------------------------------
            // Send Item
            // ------------------------------------------------------------------
            case "senditem": {
                System.out.println("[Discord] Received senditem command. Raw data: " + data);
                // Node.js SendItemCommand sends: username, itemid, amount
                String itemPlayer  = data.optString("username", "");
                int    itemId      = data.optInt("itemid", 0);
                int    amount      = data.optInt("amount", 1);
                String author      = data.optString("username_sender",
                                     data.optString("author", "Discord Bot"));
                String channel     = data.optString("channel",
                                     String.valueOf(Channels.ADMIN_COMMANDS));
                System.out.println("[Discord] senditem -> player='" + itemPlayer
                    + "' itemId=" + itemId + " amount=" + amount
                    + " author='" + author + "' channel=" + channel);
                executeSendItem(itemPlayer, itemId, amount, author, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Move Home
            // ------------------------------------------------------------------
            case "movehome": {
                // Node.js MoveHomeCommand sends: username
                String movePlayer = data.optString("username", "");
                String channel    = data.optString("channel",  String.valueOf(Channels.ADMIN_COMMANDS));
                System.out.println("[Discord] Received movehome command. Player='" + movePlayer
                    + "' ResponseChannel='" + channel + "'");
                executeMoveHome(movePlayer, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Kick
            // ------------------------------------------------------------------
            case "kick": {
                // FIX (BUG 4): was never handled before
                // Node.js KickPlayerCommand sends: username, reason
                String kickPlayer = data.optString("username", "");
                String reason     = data.optString("reason", "No reason provided");
                String channel    = data.optString("channel", String.valueOf(Channels.ADMIN_COMMANDS));
                System.out.println("[Discord] Received kick command. Player='" + kickPlayer
                    + "' Reason='" + reason + "' ResponseChannel='" + channel + "'");
                executeKick(kickPlayer, reason, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Char File
            // ------------------------------------------------------------------
            case "charfile": {
                String charPlayer = data.optString("username", "");
                // FIX (BUG 3 variant): use the Channels constant, not a name string
                String channel    = data.optString("channel", String.valueOf(Channels.CHAR_FILES));
                System.out.println("[Discord] Received charfile command. Player='" + charPlayer
                    + "' ResponseChannel='" + channel + "'");
                executeCharFile(charPlayer, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Log File
            // ------------------------------------------------------------------
            case "logfile": {
                String directory  = data.optString("directory", "");
                String logPlayer  = data.optString("playername", "");
                String channel    = data.optString("channel", String.valueOf(Channels.STAFF_COMMANDS));
                System.out.println("[Discord] Received logfile command."
                    + " Directory='" + directory + "' Player='" + logPlayer
                    + "' ResponseChannel='" + channel + "'");
                executeLogFile(directory, logPlayer, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Players online count  (FIX BUG 5: send players_response back)
            // ------------------------------------------------------------------
            case "players_request": {
                // FIX (BUG 4 + BUG 5): was never handled; Node.js waits for "players_response"
                System.out.println("[Discord] Received players_request. Counting online players...");
                executePlayers();
                break;
            }

            // ------------------------------------------------------------------
            // Stats request
            // ------------------------------------------------------------------
            case "stats_request": {
                // FIX (BUG 4): was never handled before
                String statsPlayer = data.optString("username", "");
                String channel     = data.optString("channel", String.valueOf(Channels.GLOBAL_CHAT));
                System.out.println("[Discord] Received stats_request. Player='" + statsPlayer
                    + "' ResponseChannel='" + channel + "'");
                executeStats(statsPlayer, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Player Info
            // ------------------------------------------------------------------
            case "playerinfo": {
                // FIX (BUG 4): was never handled before
                String infoPlayer = data.optString("username", "");
                String channel    = data.optString("channel", String.valueOf(Channels.STAFF_COMMANDS));
                System.out.println("[Discord] Received playerinfo command. Player='" + infoPlayer
                    + "' ResponseChannel='" + channel + "'");
                executePlayerInfo(infoPlayer, channel);
                break;
            }

            // ------------------------------------------------------------------
            // Listen toggle
            // ------------------------------------------------------------------
            case "listen": {
                System.out.println("[Discord] Received listen toggle command.");
                executeListen();
                break;
            }

            // ------------------------------------------------------------------
            // Backup
            // ------------------------------------------------------------------
            case "backup": {
                System.out.println("[Discord] Received backup command.");
                executeBackup();
                break;
            }

            default:
                System.out.println("[Discord] WARNING: Unknown message type '" + type
                    + "'. Full data: " + data);
                break;
        }
    }

    // -----------------------------------------------------------------------
    // Command executors
    // Each method runs the game-side action, then calls sendToDiscord()
    // with a NUMERIC channel ID (snowflake) so Node.js can route it.
    // -----------------------------------------------------------------------

    private static void executeKill(String playerName, String responseChannelId) {
        System.out.println("[Discord] Executing kill -> target='" + playerName + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Kill failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Kill failed: no player name provided.");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            System.out.println("[Discord] Kill failed: player '" + playerName + "' not found online.");
            sendToDiscord(responseChannelId, "❌ Kill failed: player **" + playerName + "** is not online.");
            return;
        }

        System.out.println("[Discord] Submitting PlayerDeathTask for '" + playerName + "'...");
        TaskManager.submit(new PlayerDeathTask(target));

        String result = "☠️ Player **" + playerName + "** has been killed.";
        System.out.println("[Discord] Kill successful. Sending result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeAnnounce(String message, String author, String responseChannelId) {
        System.out.println("[Discord] Executing announce. Author='" + author
            + "' Message='" + message + "'");

        if (message.isEmpty()) {
            System.out.println("[Discord] Announce failed: empty message.");
            sendToDiscord(responseChannelId, "❌ Announce failed: message was empty.");
            return;
        }

        System.out.println("[Discord] Broadcasting to all players: " + message);
        World.sendBroadcastMessage(message);

        String result = "📢 Announcement sent by **" + author + "**: " + message;
        System.out.println("[Discord] Announce complete. Sending confirmation to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeSendItem(String playerName, int itemId, int amount,
                                        String author, String responseChannelId) {
        System.out.println("[Discord] Executing senditem -> player='" + playerName
            + "' itemId=" + itemId + " amount=" + amount);

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Senditem failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Send item failed: no player name provided.");
            return;
        }
        if (itemId <= 0) {
            System.out.println("[Discord] Senditem failed: invalid itemId=" + itemId);
            sendToDiscord(responseChannelId, "❌ Send item failed: invalid item ID (" + itemId + ").");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            System.out.println("[Discord] Senditem failed: player '" + playerName + "' not online.");
            sendToDiscord(responseChannelId, "❌ Send item failed: player **" + playerName + "** is not online.");
            return;
        }

        ItemDefinition itemDef = ItemDefinition.forId(itemId);
        if (itemDef == null) {
            System.out.println("[Discord] Senditem failed: no ItemDefinition for id=" + itemId);
            sendToDiscord(responseChannelId, "❌ Send item failed: unknown item ID " + itemId + ".");
            return;
        }

        System.out.println("[Discord] Adding " + amount + "x " + itemDef.getName()
            + " (id=" + itemId + ") to " + playerName + "'s bank.");
        target.getBank(0).add(itemId, amount);
        target.sendMessage("<shad=0>@red@Check your Bank! <shad=0>@red@You received "
            + amount + "x " + itemDef.getName() + " from Discord.");

        // FIX (BUG 3): pass the numeric snowflake ID, not the string "admin_commands"
        String logMsg = "```[GIVEITEM] " + author + " gave " + playerName
            + " x" + amount + " " + itemDef.getName() + " (id:" + itemId + ")```";
        System.out.println("[Discord] Logging senditem to admin_commands channel: " + logMsg);
        sendToDiscord(String.valueOf(Channels.ADMIN_COMMANDS), logMsg);

        String result = "✅ Sent " + amount + "x **" + itemDef.getName()
            + "** to **" + playerName + "**'s bank.";
        System.out.println("[Discord] Senditem complete. Sending result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeMoveHome(String playerName, String responseChannelId) {
        System.out.println("[Discord] Executing movehome -> player='" + playerName + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Movehome failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Move home failed: no player name provided.");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            System.out.println("[Discord] Movehome failed: player '" + playerName + "' not online.");
            sendToDiscord(responseChannelId, "❌ Move home failed: player **" + playerName + "** is not online.");
            return;
        }

        Position homePos = new Position(3167 + Misc.random(0, 2), 3544 + Misc.random(0, 2), 0);
        System.out.println("[Discord] Teleporting '" + playerName + "' to home at " + homePos);
        TeleportHandler.teleportPlayer(target, homePos, TeleportType.ANCIENT);
        target.sendMessage("You have been moved to home by an admin.");

        String result = "🏠 Player **" + playerName + "** has been moved to home.";
        System.out.println("[Discord] Movehome complete. Sending result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeKick(String playerName, String reason, String responseChannelId) {
        // FIX (BUG 4): new case — was never handled before
        System.out.println("[Discord] Executing kick -> player='" + playerName
            + "' reason='" + reason + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Kick failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Kick failed: no player name provided.");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            System.out.println("[Discord] Kick failed: player '" + playerName + "' not online.");
            sendToDiscord(responseChannelId, "❌ Kick failed: player **" + playerName + "** is not online.");
            return;
        }

        System.out.println("[Discord] Disconnecting player '" + playerName + "'. Reason: " + reason);
        target.sendMessage("You have been kicked. Reason: " + reason);
        target.getSession().getChannel().close();

        String result = "👢 Player **" + playerName + "** has been kicked. Reason: " + reason;
        System.out.println("[Discord] Kick complete. Sending result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeCharFile(String playerName, String responseChannelId) {
        System.out.println("[Discord] Executing charfile -> player='" + playerName + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Charfile failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Charfile failed: no player name provided.");
            return;
        }

        java.io.File charFile = new java.io.File("data/saves/characters/" + playerName + ".json");
        if (!charFile.exists()) {
            System.out.println("[Discord] Charfile failed: file not found at " + charFile.getAbsolutePath());
            sendToDiscord(responseChannelId, "❌ No character file found for **" + playerName + "**.");
            return;
        }

        System.out.println("[Discord] Character file found: " + charFile.getAbsolutePath()
            + " (" + (charFile.length() / 1024) + " KB). Sending as file via Node.js...");

        // Read the file and send it as a base64-encoded file message
        // Node.js websocket.js handleFileMessage() handles { type:"file", channel, filename, content }
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(charFile.toPath());
            String base64Content = java.util.Base64.getEncoder().encodeToString(bytes);

            JSONObject fileMsg = new JSONObject();
            fileMsg.put("type",     "file");
            fileMsg.put("channel",  responseChannelId);
            fileMsg.put("filename", playerName + ".json");
            fileMsg.put("content",  base64Content);

            System.out.println("[Discord] Sending charfile to channel " + responseChannelId
                + " (" + bytes.length + " bytes, base64 encoded).");
            enqueue(fileMsg);
            processMessageQueue();
        } catch (Exception e) {
            System.out.println("[Discord] Charfile error reading file: " + e.getMessage());
            e.printStackTrace();
            sendToDiscord(responseChannelId, "❌ Error reading character file: " + e.getMessage());
        }
    }

    private static void executeLogFile(String directory, String playerName, String responseChannelId) {
        System.out.println("[Discord] Executing logfile -> directory='" + directory
            + "' player='" + playerName + "'");

        if (directory.isEmpty() || playerName.isEmpty()) {
            System.out.println("[Discord] Logfile failed: missing directory or player name.");
            sendToDiscord(responseChannelId, "❌ Logfile failed: directory and player name are required.");
            return;
        }

        String logPath = "data/logs/" + directory + "/" + playerName + ".txt";
        java.io.File logFile = new java.io.File(logPath);
        System.out.println("[Discord] Looking for log file at: " + logFile.getAbsolutePath());

        if (!logFile.exists()) {
            System.out.println("[Discord] Logfile failed: file not found at " + logFile.getAbsolutePath());
            sendToDiscord(responseChannelId,
                "❌ No log file found for **" + playerName + "** in `" + directory + "`.");
            return;
        }

        System.out.println("[Discord] Log file found: " + logFile.getAbsolutePath()
            + " (" + (logFile.length() / 1024) + " KB). Sending as file...");
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(logFile.toPath());
            String base64Content = java.util.Base64.getEncoder().encodeToString(bytes);

            JSONObject fileMsg = new JSONObject();
            fileMsg.put("type",     "file");
            fileMsg.put("channel",  responseChannelId);
            fileMsg.put("filename", playerName + "_" + directory + ".txt");
            fileMsg.put("content",  base64Content);

            System.out.println("[Discord] Sending logfile to channel " + responseChannelId
                + " (" + bytes.length + " bytes).");
            enqueue(fileMsg);
            processMessageQueue();
        } catch (Exception e) {
            System.out.println("[Discord] Logfile error reading file: " + e.getMessage());
            e.printStackTrace();
            sendToDiscord(responseChannelId, "❌ Error reading log file: " + e.getMessage());
        }
    }

    private static void executePlayers() {
        // FIX (BUG 5): Node.js PlayersCommand waits for a "players_response" WS message.
        // Java must send { type: "players_response", count: N } back over the socket.
        int count = World.getPlayers().size();
        System.out.println("[Discord] executePlayers: " + count + " players online. Sending players_response...");

        JSONObject response = new JSONObject();
        response.put("type",  "players_response");
        response.put("count", count);

        System.out.println("[Discord] Sending players_response: " + response);
        enqueue(response);
        processMessageQueue();
    }

    private static void executeStats(String playerName, String responseChannelId) {
        // FIX (BUG 4): new case — was never handled before
        System.out.println("[Discord] Executing stats -> player='" + playerName + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Stats failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Stats failed: no player name provided.");
            return;
        }

        Player player = World.getPlayerByName(playerName);
        if (player == null) {
            System.out.println("[Discord] Stats failed: player '" + playerName + "' not online.");
            sendToDiscord(responseChannelId,
                "❌ Stats failed: player **" + playerName + "** is not online.");
            return;
        }

        int combatLevel = player.getSkillManager().getCombatLevel();
        int totalLevel  = player.getSkillManager().getTotalLevel();
        long totalExp   = player.getSkillManager().getTotalExp();

        System.out.println("[Discord] Stats for '" + playerName + "': combat=" + combatLevel
            + " total=" + totalLevel + " xp=" + totalExp);

        String result = "📊 **" + playerName + "** — Combat: " + combatLevel
            + " | Total Level: " + totalLevel
            + " | Total XP: " + String.format("%,d", totalExp);

        System.out.println("[Discord] Sending stats result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executePlayerInfo(String playerName, String responseChannelId) {
        // FIX (BUG 4): new case — was never handled before
        System.out.println("[Discord] Executing playerinfo -> player='" + playerName + "'");

        if (playerName.isEmpty()) {
            System.out.println("[Discord] Playerinfo failed: no player name provided.");
            sendToDiscord(responseChannelId, "❌ Player info failed: no player name provided.");
            return;
        }

        Player player = World.getPlayerByName(playerName);
        if (player == null) {
            System.out.println("[Discord] Playerinfo failed: player '" + playerName + "' not online.");
            sendToDiscord(responseChannelId,
                "❌ Player info: **" + playerName + "** is not online.");
            return;
        }

        int combatLevel = player.getSkillManager().getCombatLevel();
        int totalLevel  = player.getSkillManager().getTotalLevel();
        int rights      = player.getRights().ordinal();

        System.out.println("[Discord] Playerinfo for '" + playerName + "': combat=" + combatLevel
            + " totalLevel=" + totalLevel + " rights=" + rights
            + " pos=" + player.getPosition());

        String result = "🔍 **" + playerName + "**"
            + " | Combat: " + combatLevel
            + " | Total Level: " + totalLevel
            + " | Rights: " + rights
            + " | Location: " + player.getPosition();

        System.out.println("[Discord] Sending playerinfo result to channel " + responseChannelId);
        sendToDiscord(responseChannelId, result);
    }

    private static void executeListen() {
        boolean nowListening = !com.ruse.world.content.discord.commands.impl.ListenCommand.isListening();
        System.out.println("[Discord] Toggling clan chat listen state -> " + nowListening);
        ClanChatManager.setDiscordListening(nowListening);
        System.out.println("[Discord] Clan chat listening is now: " + (nowListening ? "ENABLED" : "DISABLED"));
    }

    private static void executeBackup() {
        System.out.println("[Discord] Executing backup command...");
        // TODO: implement actual backup logic (e.g. BackupManager.createBackup())
        System.out.println("[Discord] Backup stub executed. Implement BackupManager.createBackup() here.");
    }

    private static void handleChatRelay(JSONObject data) {
        // Messages from Discord users relayed into the game (e.g. clan chat bridging)
        String username = data.optString("username", "Discord");
        String message  = data.optString("message",  "");
        String channel  = data.optString("channel",  "");

        System.out.println("[Discord] Chat relay - user='" + username
            + "' channel='" + channel + "' message='" + message + "'");

        if (message.isEmpty()) {
            System.out.println("[Discord] Chat relay ignored: empty message.");
            return;
        }

        // Relay into game global/clan chat — adjust to your actual broadcast API
        World.sendBroadcastMessage("[Discord] " + username + ": " + message);
        System.out.println("[Discord] Chat relay broadcast to game: [Discord] " + username + ": " + message);
    }

    // -----------------------------------------------------------------------
    // Outbound message queue
    // -----------------------------------------------------------------------

    private static void processMessageQueue() {
        try {
            if (messageQueue.isEmpty()) return;
            WebSocketClient client = discordClient;
            if (client == null || !client.isOpen()) {
                warnNotOpen();
                return;
            }

            Boolean token = rateLimitSemaphore.poll(100, TimeUnit.MILLISECONDS);
            if (token != null) {
                JSONObject message = messageQueue.poll();
                if (message != null) {
                    String msgStr = message.toString();
                    System.out.println("[Discord] Sending outbound WS message: " + msgStr);
                    client.send(msgStr);
                }
                rateLimitSemaphore.offer(true);
            }
        } catch (Exception e) {
            System.out.println("[Discord] ERROR processing message queue: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------------------------------------------
    // Reconnection
    // -----------------------------------------------------------------------

    /** Schedules at most one pending reconnect, with capped exponential backoff. */
    private static void scheduleReconnect() {
        if (shuttingDown || !reconnectScheduled.compareAndSet(false, true)) return;
        int attempt = reconnectAttempts.incrementAndGet();
        long delay = Math.min(MAX_RECONNECT_DELAY, RECONNECT_DELAY << Math.min(attempt - 1, 5));
        try {
            scheduler.schedule(WebSocketManager::reconnect, delay, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            reconnectScheduled.set(false); // scheduler already shut down
        }
    }

    private static void reconnect() {
        reconnectScheduled.set(false);
        if (shuttingDown) return;
        int attempt = reconnectAttempts.get();
        if (attempt % 10 == 0) {
            System.out.println("[Discord] Bot still unreachable (attempt " + attempt + "); retrying every "
                + (MAX_RECONNECT_DELAY / 1000) + "s.");
        }
        connect();
    }

    // -----------------------------------------------------------------------
    // Queue helpers
    // -----------------------------------------------------------------------

    /** Adds to the bounded queue; when full, the oldest message is dropped. */
    private static void enqueue(JSONObject message) {
        while (!messageQueue.offer(message)) {
            if (messageQueue.poll() != null) droppedMessages.incrementAndGet();
        }
    }

    /** Rate-limited (once per minute) notice that messages are waiting for a connection. */
    private static void warnNotOpen() {
        long now = System.currentTimeMillis();
        if (now - lastNotOpenWarning < NOT_OPEN_WARNING_INTERVAL) return;
        lastNotOpenWarning = now;
        System.out.println("[Discord] WebSocket not connected; " + messageQueue.size()
            + " message(s) waiting, " + droppedMessages.get() + " dropped so far.");
    }

    /** Best-effort synchronous drain used at shutdown. */
    private static void flushQueue(long timeoutMs) {
        WebSocketClient client = discordClient;
        if (client == null || !client.isOpen()) return;
        long deadline = System.currentTimeMillis() + timeoutMs;
        JSONObject message;
        while (System.currentTimeMillis() < deadline && (message = messageQueue.poll()) != null) {
            try {
                client.send(message.toString());
            } catch (Exception e) {
                break;
            }
        }
    }
}
