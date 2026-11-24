const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class CharFileCommand extends BaseCommand {
  constructor() {
    super('charfile', 'Request a specific character file', [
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
        type: 'charfile',
        username: username,
        secret_key: process.env.WS_SECRET_KEY,
        channel: interaction.channelId
      });
      
      await interaction.editReply(`Character file requested for ${username}.`);
    } catch (error) {
      logger.error('Error executing charfile command:', error);
      await interaction.editReply('An error occurred while requesting character file.');
    }
  }
}

module.exports = CharFileCommand; 