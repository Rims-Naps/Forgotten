package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.model.definitions.ItemDefinition;
import com.ruse.world.World;
import com.ruse.world.entity.impl.player.Player;
import com.ruse.world.content.discord.handler.DiscordManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;

/**
 * Command to send an item to a player.
 */
public class SendItemCommand extends BaseCommand {

    public SendItemCommand() {
        super();
    }

    @Override
    public String getName() {
        return "senditem";
    }

    @Override
    public String getDescription() {
        return "Send an item to a player";
    }

    @Override
    public String getUsage() {
        return "Usage: `/senditem <playername> <itemid> <amount>`";
    }

    @Override
    public boolean isAdminOnly() {
        return true;
    }

    @Override
    public int getMinArgs() {
        return 3;
    }

    @Override
    public int getMaxArgs() {
        return 3;
    }

    @Override
    protected void executeCommand(MessageReceivedEvent event, String[] args) {
        String playerName = args[0];
        int itemId;
        int amount;

        try {
            itemId = Integer.parseInt(args[1]);
            amount = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            sendError(event, "Invalid item ID or amount. Please use numbers.");
            return;
        }

        Player target = World.getPlayerByName(playerName);
        if (target == null) {
            sendError(event, "Player not found: " + playerName);
            return;
        }

        ItemDefinition itemDef = ItemDefinition.forId(itemId);
        if (itemDef == null) {
            sendError(event, "Invalid item ID: " + itemId);
            return;
        }

        // Add the item to the player's bank
        target.getBank(0).add(itemId, amount);

        // Notify the target player
        target.sendMessage("<shad=0>@red@Check your Bank!" + " <shad=0>@red@You received a(n) " + itemDef.getName() + " <shad=0>@red@from Discord");

        // Send success message
        if (event != null) {
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.GREEN)
                    .setTitle("Item Sent")
                    .setDescription("Successfully sent " + amount + "x " + itemDef.getName() + " to " + playerName + "'s bank")
                    .setFooter("Command executed by " + event.getAuthor().getName());

            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        } else {
            System.out.println("[Discord] Successfully sent " + amount + "x " + itemDef.getName() + " to " + playerName + "'s bank");
        }
    }
} 