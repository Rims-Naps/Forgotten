const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class PlayersCommand extends BaseCommand {
  constructor() {
    super('players', 'Get the current number of players online');
  }

  async execute(interaction, websocketService) {
    try {
      // Defer the reply since this might take a moment
      await interaction.deferReply();
      
      // Send a request to the game server to get player count
      const response = await new Promise((resolve) => {
        // Set up a one-time listener for the response
        const responseHandler = (data) => {
          if (data.type === 'players_response') {
            websocketService.removeListener('message', responseHandler);
            resolve(data);
          }
        };
        
        // Add the listener
        websocketService.on('message', responseHandler);
        
        // Send the request
        websocketService.sendMessage({
          type: 'players_request',
          secret_key: process.env.WS_SECRET_KEY
        });
        
        // Set a timeout in case the server doesn't respond
        setTimeout(() => {
          websocketService.removeListener('message', responseHandler);
          resolve({ count: 'unknown' });
        }, 5000);
      });
      
      // Send the response
      await interaction.editReply(`There are currently ${response.count} players online.`);
    } catch (error) {
      logger.error('Error executing players command:', error);
      await interaction.editReply('An error occurred while fetching player count.');
    }
  }
}

module.exports = PlayersCommand; 