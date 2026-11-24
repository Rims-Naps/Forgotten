package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to check the bot's latency.
 */
public class PingCommand extends BaseCommand {

    public PingCommand() {
        super();
    }

    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public String getDescription() {
        return "Check the bot's latency";
    }

    @Override
    public String getUsage() {
        return "Usage: `/ping`";
    }

    @Override
    public boolean isAdminOnly() {
        return false;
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
        long ping = event.getJDA().getGatewayPing();

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(Color.BLUE)
                .setTitle("Bot Latency")
                .setDescription("Pong! 🏓")
                .addField("Latency", ping + "ms", false)
                .setFooter("Command executed by " + event.getAuthor().getName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
} 