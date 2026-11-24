package com.ruse.world.content.discord.commands.impl;

import com.ruse.engine.task.TaskManager;
import com.ruse.engine.task.impl.PlayerDeathTask;
import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.World;
import com.ruse.world.entity.impl.player.Player;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to kill a player.
 */
public class KillCommand extends BaseCommand {

    public KillCommand() {
        super();
    }

    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public String getDescription() {
        return "Kill a player";
    }

    @Override
    public String getUsage() {
        return "Usage: `/kill <playername>`";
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
        String playerName = null;

        // Try to find the player name in the arguments
        for (int i = 0; i < args.length; i++) {
            if (args[i].equalsIgnoreCase("player") || args[i].equalsIgnoreCase("username")) {
                if (i + 1 < args.length) {
                    playerName = args[i + 1];
                    break;
                }
            }
        }

        // If no player name found in arguments, use the first argument
        if (playerName == null && args.length > 0) {
            playerName = args[0];
        }

        if (playerName == null || playerName.isEmpty()) {
            sendError(event, "No player name provided");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            sendError(event, "Player not found: " + playerName);
            return;
        }

        TaskManager.submit(new PlayerDeathTask(target));

        // Send success message
        if (event != null) {
            // Discord response
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.GREEN)
                    .setTitle("Player Killed")
                    .setDescription("Successfully killed player: " + playerName)
                    .setFooter("Command executed by " + event.getAuthor().getName());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        } else {
            // WebSocket response - simple console message
            System.out.println("[Discord] Successfully killed player: " + playerName);
        }
    }
}