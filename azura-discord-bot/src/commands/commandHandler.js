const { REST } = require('@discordjs/rest');
const { Routes } = require('discord-api-types/v9');
const logger = require('../utils/logger');
const CommandFactory = require('./CommandFactory');

class CommandHandler {
  constructor(client, websocketService) {
    this.client = client;
    this.websocketService = websocketService;
    this.commandFactory = new CommandFactory();
  }

  async deployCommands(guildId) {
    const rest = new REST({ version: '9' }).setToken(process.env.DISCORD_TOKEN);
    
    try {
      logger.info('Started refreshing application (/) commands.');

      await rest.put(
        Routes.applicationGuildCommands(process.env.CLIENT_ID, guildId),
        { body: this.commandFactory.getCommandsForDiscord() }
      );

      logger.info('Successfully reloaded application (/) commands.');
    } catch (error) {
      logger.error('Error deploying commands:', error);
    }
  }

  async handleCommand(interaction) {
    const { commandName } = interaction;
    const command = this.commandFactory.getCommand(commandName);
    
    if (command) {
      try {
        await command.execute(interaction, this.websocketService);
      } catch (error) {
        logger.error(`Error executing command ${commandName}:`, error);
        await interaction.reply({ 
          content: 'There was an error executing this command.', 
          ephemeral: true 
        });
      }
    } else {
      logger.warn(`Unknown command: ${commandName}`);
      await interaction.reply({ 
        content: 'Unknown command', 
        ephemeral: true 
      });
    }
  }
}

module.exports = CommandHandler; 