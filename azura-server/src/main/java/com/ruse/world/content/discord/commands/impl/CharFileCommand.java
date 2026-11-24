package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.utils.FileUpload;

import java.awt.Color;
import java.io.File;

/**
 * Command to retrieve a player's character file.
 */
public class CharFileCommand extends BaseCommand {

    public CharFileCommand() {
        super();
    }

    @Override
    public String getName() {
        return "charfile";
    }

    @Override
    public String getDescription() {
        return "Retrieve a player's character file";
    }

    @Override
    public String getUsage() {
        return "Usage: `/charfile <playername>`";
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
        File charFile = new File("data/saves/characters/" + playerName + ".json");

        if (!charFile.exists()) {
            sendError(event, "Character file not found for player: " + playerName);
            return;
        }

        try {
            // Create embed
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.GREEN)
                    .setTitle("Character File: " + playerName)
                    .setDescription("File size: " + (charFile.length() / 1024) + " KB")
                    .setFooter("Requested by " + event.getAuthor().getName());

            // Send the file and embed
            event.getChannel()
                    .sendFiles(FileUpload.fromData(charFile, playerName + ".json"))
                    .setEmbeds(embed.build())
                    .queue();
        } catch (Exception e) {
            sendError(event, "Error handling character file: " + e.getMessage());
        }
    }
}