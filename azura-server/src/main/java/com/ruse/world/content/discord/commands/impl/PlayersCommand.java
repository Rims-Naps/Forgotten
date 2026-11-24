package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.World;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to display online players.
 */
public class PlayersCommand extends BaseCommand {

    public PlayersCommand() {
        super();
    }

    @Override
    public String getName() {
        return "players";
    }

    @Override
    public String getDescription() {
        return "Display online players";
    }

    @Override
    public String getUsage() {
        return "Usage: `/players`";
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
        int playerCount = World.getPlayers().size();

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(Color.GREEN)
                .setTitle("Online Players")
                .setDescription("There are currently " + playerCount + " players online.")
                .setFooter("Command executed by " + event.getAuthor().getName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
} 