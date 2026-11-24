package com.ruse.world.content.discord.handler;

import com.ruse.world.content.discord.integration.WebSocketManager;
import java.util.logging.Logger;

/**
 * Manager for Discord functionality.
 * Handles WebSocket communication with the JavaScript Discord bot.
 *
 * The integration can be switched off without touching code:
 *   -Ddiscord.enabled=false      (JVM system property, takes precedence)
 *   DISABLE_DISCORD=true         (environment variable, e.g. set by startup.bat)
 * When disabled, every public method is a silent no-op: no WebSocket client,
 * no threads, no reconnect loop, no queued messages.
 * If neither is set, Discord stays enabled (previous behaviour).
 */
public class DiscordManager {
    private static final Logger logger = Logger.getLogger(DiscordManager.class.getName());

    private static final boolean ENABLED = resolveEnabled();

    private static boolean resolveEnabled() {
        String prop = System.getProperty("discord.enabled");
        if (prop != null && !prop.trim().isEmpty()) {
            return Boolean.parseBoolean(prop.trim());
        }
        String disable = System.getenv("DISABLE_DISCORD");
        return disable == null || !disable.trim().equalsIgnoreCase("true");
    }

    /** @return true if the Discord bridge is enabled for this JVM. */
    public static boolean isEnabled() {
        return ENABLED;
    }

    /**
     * Initialize the Discord manager.
     * Starts the (asynchronous) WebSocket connection to the JavaScript bot.
     */
    public static void initialize() {
        if (!ENABLED) {
            logger.info("Discord integration is disabled; skipping the WebSocket bridge.");
            return;
        }
        try {
            WebSocketManager.initialize();
            logger.info("Discord manager started (connection to the bot is established asynchronously)");
        } catch (Exception e) {
            logger.severe("Failed to initialize Discord manager: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send a message to a Discord channel via WebSocket.
     * @param message The message to send
     * @param channelId The channel ID
     */
    public static void sendMessage(String message, long channelId) {
        if (!ENABLED) {
            return;
        }
        try {
            logger.fine("Sending message to Discord: " + message);
            WebSocketManager.sendToDiscord(String.valueOf(channelId), message);
        } catch (Exception e) {
            logger.severe("Failed to send message to Discord: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Shutdown the Discord manager.
     * Closes the WebSocket connection.
     */
    public static void shutdown() {
        if (!ENABLED) {
            return;
        }
        try {
            WebSocketManager.shutdown();
            logger.info("Discord manager shutdown successfully");
        } catch (Exception e) {
            logger.severe("Error during Discord manager shutdown: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
