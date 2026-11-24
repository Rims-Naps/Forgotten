package com.ruse.world.content.discord.commands.impl;

import com.ruse.model.Locations;
import com.ruse.model.Position;
import com.ruse.util.Misc;
import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.World;
import com.ruse.world.content.transportation.TeleportHandler;
import com.ruse.world.content.transportation.TeleportType;
import com.ruse.world.entity.impl.player.Player;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to move a player to their home location.
 */
public class MoveHomeCommand extends BaseCommand {

    public MoveHomeCommand() {
        super();
    }

    @Override
    public String getName() {
        return "movehome";
    }

    @Override
    public String getDescription() {
        return "Move a player to their home location";
    }

    @Override
    public String getUsage() {
        return "Usage: `/movehome <playername>`";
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
        String playerName = args[0];
        Player player = World.getPlayerByName(playerName);

        if (player == null) {
            sendError(event, "Player not found: " + playerName);
            return;
        }

        // Move the player to their home location
        Position pos = new Position(3167 +- Misc.random(0,2), 3544+- Misc.random(0,2), 0);
        TeleportHandler.teleportPlayer(player, pos, TeleportType.ANCIENT);
        player.sendMessage("YOU HAVE BEEN MOVED TO HOME BY AN ADMIN");

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(Color.GREEN)
                .setTitle("Player Moved")
                .setDescription("Player " + playerName + " has been moved to their home location.")
                .setFooter("Command executed by " + event.getAuthor().getName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
} 