const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class PlayerInfoCommand extends BaseCommand {
  constructor() {
    super('playerinfo', 'Get information about a player', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'username',
        description: 'The username of the player',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const username = interaction.options.getString('username');
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'playerinfo',
        username: username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply(`Requesting information for player: ${username}...`);
    } catch (error) {
      logger.error('Error executing playerinfo command:', error);
      await interaction.editReply('An error occurred while requesting player information.');
    }
  }
}

module.exports = PlayerInfoCommand; 