const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class ListenCommand extends BaseCommand {
  constructor() {
    super('listen', 'Toggle listening to global chat');
  }

  async execute(interaction, websocketService) {
    try {
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'listen',
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply('Toggled listening to global chat.');
    } catch (error) {
      logger.error('Error executing listen command:', error);
      await interaction.editReply('An error occurred while toggling listening.');
    }
  }
}

module.exports = ListenCommand; 