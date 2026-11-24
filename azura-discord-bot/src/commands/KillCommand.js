const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class KillCommand extends BaseCommand {
  constructor() {
    super('kill', 'Kill an online player', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'username',
        description: 'The username of the player to kill',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      // Get the username from the interaction
      const username = interaction.options.getString('username');
      
      // Defer the reply
      await interaction.deferReply();
      
      // Send the kill command to the game server
      websocketService.sendMessage({
        type: 'kill',
        username: username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      // Send a confirmation
      await interaction.editReply(`Kill command executed on ${username}.`);
    } catch (error) {
      logger.error('Error executing kill command:', error);
      await interaction.editReply('An error occurred while executing the kill command.');
    }
  }
}

module.exports = KillCommand; 