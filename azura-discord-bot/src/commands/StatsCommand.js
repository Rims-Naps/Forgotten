const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class StatsCommand extends BaseCommand {
  constructor() {
    super('stats', 'Get server statistics');
  }

  async execute(interaction, websocketService) {
    try {
      await interaction.deferReply();
      
      // Send the stats request to the game server
      websocketService.sendMessage({
        type: 'stats_request',
        secret_key: process.env.WS_SECRET_KEY
      });
      
      // Send a confirmation
      await interaction.editReply('Requesting server stats...');
    } catch (error) {
      logger.error('Error executing stats command:', error);
      await interaction.editReply('An error occurred while requesting server stats.');
    }
  }
}

module.exports = StatsCommand; 