const { ApplicationCommandOptionType } = require('discord.js');
const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class LogFileCommand extends BaseCommand {
  constructor() {
    super('logfile', 'Retrieve a specific log file', [
      {
        type: ApplicationCommandOptionType.String,
        name: 'directory',
        description: 'The log directory to search in',
        required: true,
        choices: [
          { name: 'Chat Logs', value: 'chat' },
          { name: 'Command Logs', value: 'commands' },
          { name: 'Login Logs', value: 'logins' },
          { name: 'Login WIP Logs', value: 'loginsWIP' },
          { name: 'NPC Drop Logs', value: 'npcdrops' },
          { name: 'Other Logs', value: 'other' },
          { name: 'Pickup Logs', value: 'pickups' },
          { name: 'Private Message Logs', value: 'pms' },
          { name: 'Trade Logs', value: 'trades' }
        ]
      },
      {
        type: ApplicationCommandOptionType.String,
        name: 'playername',
        description: 'The player\'s name to search for',
        required: true
      }
    ]);
  }

  async execute(interaction, websocketService) {
    try {
      const directory = interaction.options.getString('directory');
      const playerName = interaction.options.getString('playername');
      
      // Defer the reply since this might take some time
      await interaction.deferReply({ ephemeral: true });
      
      // Send the request to the backend
      websocketService.sendMessage({
        type: 'logfile',
        directory: directory,
        playername: playerName,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      // Send initial response
      await interaction.editReply({
        content: `Fetching log file for ${playerName} from ${directory} directory...`,
        ephemeral: true
      });
    } catch (error) {
      logger.error('Error executing logfile command:', error);
      await interaction.editReply({
        content: 'An error occurred while requesting log file.',
        ephemeral: true
      });
    }
  }
}

module.exports = LogFileCommand; 