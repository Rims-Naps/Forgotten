package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.World;
import com.ruse.world.entity.impl.player.Player;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to display player statistics.
 */
public class StatsCommand extends BaseCommand {

    public StatsCommand() {
        super("stats");
    }

    @Override
    public String getName() {
        return "stats";
    }

    @Override
    public String getDescription() {
        return "Display player statistics";
    }

    @Override
    public String getUsage() {
        return "Usage: `::stats <playername>`";
    }

    @Override
    public boolean isAdminOnly() {
        return false;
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
        String playerName = args[0];
        Player player = World.getPlayerByName(playerName);
        
        if (player == null) {
            sendError(event, "Player not found: " + playerName);
            return;
        }
        
        EmbedBuilder embed = new EmbedBuilder()
            .setColor(Color.BLUE)
            .setTitle("Player Statistics: " + playerName)
            .addField("Combat Level", String.valueOf(player.getSkillManager().getCombatLevel()), true)
            .addField("Total Level", String.valueOf(player.getSkillManager().getTotalLevel()), true)
            .addField("Total XP", String.valueOf(player.getSkillManager().getTotalExp()), true)
            .setFooter("Command executed by " + event.getAuthor().getName());
        
        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
} 