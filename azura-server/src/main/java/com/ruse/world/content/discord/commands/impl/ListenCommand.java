package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.content.clan.ClanChatManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to toggle listening to in-game clan chat.
 */
public class ListenCommand extends BaseCommand {

    private static boolean isListening = true;

    public ListenCommand() {
        super();
    }

    @Override
    public String getName() {
        return "listen";
    }

    @Override
    public String getDescription() {
        return "Toggle listening to in-game clan chat";
    }

    @Override
    public String getUsage() {
        return "Usage: `/listen`";
    }

    @Override
    public boolean isAdminOnly() {
        return true;
    }

    @Override
    public int getMinArgs() {
        return 0;
    }

    @Override
    public int getMaxArgs() {
        return 0;
    }

    @Override
    protected void executeCommand(MessageReceivedEvent event, String[] args) {
        // Toggle the listening state
        isListening = !isListening;

        // Update the clan chat manager's listening state
        ClanChatManager.setDiscordListening(isListening);

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(isListening ? Color.GREEN : Color.RED)
                .setTitle("Clan Chat Listening Status")
                .setDescription("Listening to in-game clan chat is now " + (isListening ? "enabled" : "disabled"))
                .setFooter("Command executed by " + event.getAuthor().getName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }

    /**
     * Get the current listening state
     * @return true if listening is enabled, false otherwise
     */
    public static boolean isListening() {
        return isListening;
    }
} 