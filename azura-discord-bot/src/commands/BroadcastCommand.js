const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class BroadcastCommand extends BaseCommand {
  constructor() {
    super('broadcast', 'Broadcast a message to all players', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'message',
        description: 'The message to broadcast',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const message = interaction.options.getString('message');
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'broadcast',
        message: message,
        username: interaction.user.username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply('Broadcasting message...');
    } catch (error) {
      logger.error('Error executing broadcast command:', error);
      await interaction.editReply('An error occurred while broadcasting the message.');
    }
  }
}

module.exports = BroadcastCommand; 