const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class AnnouncementCommand extends BaseCommand {
  constructor() {
    super('announce', 'Send an announcement to all players in the game', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'message',
        description: 'The announcement message to send',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      // Get the message from the interaction
      const message = interaction.options.getString('message');
      
      // Defer the reply
      await interaction.deferReply();
      
      // Send the announcement to the game server
      websocketService.sendMessage({
        type: 'announce',
        message: message,
        username: interaction.user.username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      // Send a confirmation
      await interaction.editReply(`Announcement sent: "${message}"`);
    } catch (error) {
      logger.error('Error executing announcement command:', error);
      await interaction.editReply('An error occurred while sending the announcement.');
    }
  }
}

module.exports = AnnouncementCommand; 