package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Command to retrieve log files.
 */
public class LogFileCommand extends BaseCommand {

    private static final List<String> VALID_DIRECTORIES = Arrays.asList(
            "chat", "commands", "logins", "loginsWIP", "npcdrops",
            "other", "pickups", "pms", "trades"
    );

    public LogFileCommand() {
        super("logfile");
    }

    @Override
    public String getName() {
        return "logfile";
    }

    @Override
    public String getDescription() {
        return "Retrieve a specific log file";
    }

    @Override
    public String getUsage() {
        return "Usage: `/logfile <directory> <playername>`\n" +
                "Available directories: chat, commands, logins, loginsWIP, npcdrops, other, pickups, pms, trades";
    }

    @Override
    public boolean isAdminOnly() {
        return true;
    }

    @Override
    public int getMinArgs() {
        return 2;
    }

    @Override
    public int getMaxArgs() {
        return 2;
    }

    @Override
    protected void executeCommand(MessageReceivedEvent event, String[] args) {
        String directory = args[0].toLowerCase();
        String playerName = args[1];

        // Validate directory
        if (!VALID_DIRECTORIES.contains(directory)) {
            sendError(event, "Invalid directory. Available directories: " + String.join(", ", VALID_DIRECTORIES));
            return;
        }

        // Construct the log file path
        String logPath = "data/logs/" + directory + "/" + playerName + ".txt";
        File logFile = new File(logPath);

        if (!logFile.exists()) {
            sendError(event, "Log file not found for player: " + playerName);
            return;
        }

        // Create embed with log file information
        EmbedBuilder embed = new EmbedBuilder()
                .setColor(Color.BLUE)
                .setTitle("Log File Information")
                .addField("Player", playerName, false)
                .addField("Directory", directory, false)
                .addField("File Path", logFile.getAbsolutePath(), false)
                .setFooter("Command executed by " + event.getAuthor().getName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
} 