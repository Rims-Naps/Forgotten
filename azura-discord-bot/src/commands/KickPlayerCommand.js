const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class KickPlayerCommand extends BaseCommand {
  constructor() {
    super('kick', 'Kick a player from the server', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'username',
        description: 'The username of the player to kick',
        required: true
      },
      {
        type: ApplicationCommandOptionType.String,
        name: 'reason',
        description: 'The reason for kicking the player',
        required: false
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const username = interaction.options.getString('username');
      const reason = interaction.options.getString('reason') || 'No reason provided';
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'kick',
        username: username,
        reason: reason,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply(`Kicking player: ${username} for reason: ${reason}`);
    } catch (error) {
      logger.error('Error executing kick command:', error);
      await interaction.editReply('An error occurred while kicking the player.');
    }
  }
}

module.exports = KickPlayerCommand; 