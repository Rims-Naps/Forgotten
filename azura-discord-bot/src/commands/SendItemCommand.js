const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class SendItemCommand extends BaseCommand {
  constructor() {
    super('senditem', 'Send an item to a player\'s offline storage', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'username',
        description: 'The username of the player',
        required: true
      },
      {
        type: ApplicationCommandOptionType.Integer,
        name: 'itemid',
        description: 'The ID of the item to send',
        required: true
      },
      {
        type: ApplicationCommandOptionType.Integer,
        name: 'amount',
        description: 'The amount of the item to send',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const username = interaction.options.getString('username');
      const itemId = interaction.options.getInteger('itemid');
      const amount = interaction.options.getInteger('amount');
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'senditem',
        username: username,
        itemid: itemId,
        amount: amount,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply(`Added ${amount}x Item ID ${itemId} to ${username}'s offline storage.`);
    } catch (error) {
      logger.error('Error executing senditem command:', error);
      await interaction.editReply('An error occurred while sending the item.');
    }
  }
}

module.exports = SendItemCommand; 