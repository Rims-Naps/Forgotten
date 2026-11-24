package com.ruse.world.content.discord.commands;

import net.dv8tion.jda.api.EmbedBuilder;
// import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import com.ruse.world.content.discord.handler.DiscordCommandManager;

import java.awt.Color;
import java.util.logging.Logger;

/**
 * Base class for all Discord commands.
 * Provides common functionality and default implementations.
 */
public abstract class BaseCommand {

    protected static final Logger logger = Logger.getLogger(BaseCommand.class.getName());
    protected final String prefix;
    private static final String DEFAULT_PREFIX = "::";

    /**
     * Default constructor using the default prefix "::"
     */
    protected BaseCommand() {
        this(DEFAULT_PREFIX);
    }

    /**
     * Constructor with custom prefix
     * @param prefix The command prefix to use
     */
    protected BaseCommand(String prefix) {
        this.prefix = prefix;
    }

    public abstract String getName();

    public abstract String getDescription();

    public abstract String getUsage();

    public abstract boolean isAdminOnly();

    public abstract int getMinArgs();

    public abstract int getMaxArgs();

    protected abstract void executeCommand(MessageReceivedEvent event, String[] args);

    public void execute(MessageReceivedEvent event, String[] args) {
        if (event == null) {
            // WebSocket commands are not supported
            System.out.println("[Discord] WebSocket commands are not supported. Please use JDA commands.");
            return;
        }

        // Handle Discord command
        if (isAdminOnly() && !event.getMember().hasPermission(net.dv8tion.jda.api.Permission.ADMINISTRATOR)) {
            event.getChannel().sendMessage("You do not have permission to use this command.").queue();
            return;
        }

        if (args.length < getMinArgs()) {
            event.getChannel().sendMessage("Not enough arguments. Usage: " + getUsage()).queue();
            return;
        }

        if (getMaxArgs() != -1 && args.length > getMaxArgs()) {
            event.getChannel().sendMessage("Too many arguments. Usage: " + getUsage()).queue();
            return;
        }

        try {
            executeCommand(event, args);
        } catch (Exception e) {
            event.getChannel().sendMessage("An error occurred while executing the command.").queue();
            e.printStackTrace();
        }
    }

    protected void sendError(MessageReceivedEvent event, String message) {
        if (event == null) {
            System.out.println("[Discord] Error: " + message);
            return;
        }

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(Color.RED)
                .setTitle("Error")
                .setDescription(message);

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }

    /**
     * Send a message to a channel
     * @param channel The channel to send to
     * @param content The message content
     */
    protected void sendMessage(TextChannel channel, String content) {
        try {
            channel.sendMessage(content).queue();
        } catch (Exception e) {
            logger.severe("Failed to send message: " + e.getMessage());
        }
    }

    /**
     * Send a message using a MessageReceivedEvent
     * @param event The message event
     * @param content The message content
     */
    protected void sendMessage(MessageReceivedEvent event, String content) {
        event.getChannel().sendMessage(content).queue();
    }

    /**
     * Send an error message to a channel
     * @param channel The channel to send to
     * @param content The error message
     */
    protected void sendError(TextChannel channel, String content) {
        try {
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.RED)
                    .setTitle("Error")
                    .setDescription(content);
            channel.sendMessageEmbeds(embed.build()).queue();
        } catch (Exception e) {
            logger.severe("Failed to send error message: " + e.getMessage());
        }
    }

    /**
     * Send a success message to a channel
     * @param channel The channel to send to
     * @param content The success message
     */
    protected void sendSuccess(TextChannel channel, String content) {
        try {
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.GREEN)
                    .setTitle("Success")
                    .setDescription(content);
            channel.sendMessageEmbeds(embed.build()).queue();
        } catch (Exception e) {
            logger.severe("Failed to send success message: " + e.getMessage());
        }
    }

    /**
     * Send a success message using a MessageReceivedEvent
     * @param event The message event
     * @param content The success message
     */
    protected void sendSuccess(MessageReceivedEvent event, String content) {
        if (event.isFromGuild()) {
            sendSuccess(event.getChannel().asTextChannel(), content);
        } else {
            sendMessage(event, "✅ " + content);
        }
    }

    /**
     * Send an info message to a channel
     * @param channel The channel to send to
     * @param content The info message
     */
    protected void sendInfo(TextChannel channel, String content) {
        try {
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.BLUE)
                    .setTitle("Info")
                    .setDescription(content);
            channel.sendMessageEmbeds(embed.build()).queue();
        } catch (Exception e) {
            logger.severe("Failed to send info message: " + e.getMessage());
        }
    }

    /**
     * Send an info message using a MessageReceivedEvent
     * @param event The message event
     * @param content The info message
     */
    protected void sendInfo(MessageReceivedEvent event, String content) {
        if (event.isFromGuild()) {
            sendInfo(event.getChannel().asTextChannel(), content);
        } else {
            sendMessage(event, "ℹ️ " + content);
        }
    }

    /**
     * Check if the command sender has the required role permissions.
     * @param event The message event
     * @return true if the sender has the required role permissions
     */
    protected boolean hasAdminPermission(MessageReceivedEvent event) {
        if (!event.isFromGuild()) {
            return false;
        }

        // Get the member from the event
        net.dv8tion.jda.api.entities.Member member = event.getMember();
        if (member == null) {
            return false;
        }

        // Check if the member has any of the allowed roles
        long[] allowedRoleIds = {
                1302070261427867688L,
                1360333033651048586L,
                1302807977824354446L,
                1302070275403284511L
        };

        for (long roleId : allowedRoleIds) {
            if (member.getRoles().stream().anyMatch(role -> role.getIdLong() == roleId)) {
                return true;
            }
        }

        // If the member doesn't have any of the allowed roles, send a message
        if (event.isFromGuild()) {
            event.getChannel().sendMessage("You don't have permission to use this command.").queue();
        }
        return false;
    }

    /**
     * Get the command usage with prefix
     * @return The command usage with prefix
     */
    protected String getUsageWithPrefix() {
        return prefix + getUsage();
    }

    /**
     * Get the command manager instance
     * @return The command manager
     */
    protected DiscordCommandManager getCommandManager() {
        return DiscordCommandManager.getInstance();
    }
} 