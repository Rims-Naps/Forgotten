package com.ruse.world.content.discord.commands.impl;

import com.ruse.world.content.discord.commands.BaseCommand;
import com.ruse.world.content.discord.handler.DiscordCommandManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.Color;
import java.util.Map;

/**
 * Command to display help information.
 */
public class HelpCommand extends BaseCommand {

    public HelpCommand() {
        super();
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "Display help information for commands";
    }

    @Override
    public String getUsage() {
        return "Usage: `/help [command]`";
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
        return 1;
    }

    @Override
    protected void executeCommand(MessageReceivedEvent event, String[] args) {
        Map<String, BaseCommand> commands = DiscordCommandManager.getInstance().getCommands();

        if (args.length == 0) {
            // Show all commands
            EmbedBuilder embed = new EmbedBuilder()
                    .setColor(Color.BLUE)
                    .setTitle("Available Commands")
                    .setDescription("Here are all available commands. Use `/help <command>` for more information.");

            for (BaseCommand command : commands.values()) {
                if (!command.isAdminOnly() || (event != null && event.getMember().hasPermission(net.dv8tion.jda.api.Permission.ADMINISTRATOR))) {
                    embed.addField(command.getName(), command.getDescription(), false);
                }
            }

            if (event != null) {
                event.getChannel().sendMessageEmbeds(embed.build()).queue();
            } else {
                System.out.println("[Discord] Help command executed via WebSocket");
            }
        } else {
            // Show specific command help
            String commandName = args[0].toLowerCase();
            BaseCommand command = commands.get(commandName);

            if (command != null) {
                EmbedBuilder embed = new EmbedBuilder()
                        .setColor(Color.BLUE)
                        .setTitle("Command: " + command.getName())
                        .addField("Description", command.getDescription(), false)
                        .addField("Usage", command.getUsage(), false)
                        .addField("Admin Only", command.isAdminOnly() ? "Yes" : "No", false);

                if (event != null) {
                    event.getChannel().sendMessageEmbeds(embed.build()).queue();
                } else {
                    System.out.println("[Discord] Help for command: " + commandName);
                }
            } else {
                sendError(event, "Command not found: " + commandName);
            }
        }
    }
} 