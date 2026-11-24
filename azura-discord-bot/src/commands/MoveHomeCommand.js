const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class MoveHomeCommand extends BaseCommand {
  constructor() {
    super('movehome', 'Move an online player to the home area', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'username',
        description: 'The username of the player to move',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const username = interaction.options.getString('username');
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'movehome',
        username: username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply(`Player ${username} moved to home area.`);
    } catch (error) {
      logger.error('Error executing movehome command:', error);
      await interaction.editReply('An error occurred while moving the player.');
    }
  }
}

module.exports = MoveHomeCommand; 