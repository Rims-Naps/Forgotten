package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.World;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to send an announcement.
 */
public class AnnouncementCommand extends BaseCommand {

    public AnnouncementCommand() {
        super();
    }

    @Override
    public String getName() {
        return "announce";
    }

    @Override
    public String getDescription() {
        return "Send a server-wide announcement";
    }

    @Override
    public String getUsage() {
        return "Usage: `/announce <message>`";
    }

    @Override
    public boolean isAdminOnly() {
        return true;
    }

    @Override
    public int getMinArgs() {
        return 1;
    }

    @Override
    public int getMaxArgs() {
        return 1;
    }

    @Override
    protected void executeCommand(MessageReceivedEvent event, String[] args) {
        String message = args[0];

        if (message == null || message.isEmpty()) {
            sendError(event, "No message provided");
            return;
        }

        // Send announcement to all players
        World.sendBroadcastMessage( message);

        // Send success message
        if (event != null) {
            // Discord response
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.GREEN)
                    .setTitle("Announcement Sent")
                    .setDescription("Successfully sent announcement: " + message)
                    .setFooter("Command executed by " + event.getAuthor().getName());

            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        } else {
            // WebSocket response - simple console message
            System.out.println("[Discord] Successfully sent announcement: " + message);
        }
    }
} 