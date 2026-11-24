const BaseCommand = require('./BaseCommand');
const logger = require('../utils/logger');

class BackupCommand extends BaseCommand {
  constructor() {
    super('backup', 'Request a backup of character and log files');
  }

  async execute(interaction, websocketService) {
    try {
      await interaction.deferReply();
      
      websocketService.sendMessage({
        type: 'backup',
        username: interaction.user.username,
        secret_key: process.env.WS_SECRET_KEY
      });
      
      await interaction.editReply('Backup requested. This may take a few minutes.');
    } catch (error) {
      logger.error('Error executing backup command:', error);
      await interaction.editReply('An error occurred while requesting backup.');
    }
  }
}

module.exports = BackupCommand; 