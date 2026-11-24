/**
 * Base class for all slash commands
 */
class BaseCommand {
  constructor(name, description, options = []) {
    this.name = name;
    this.description = description;
    this.options = options;
  }

  /**
   * Execute the command
   * @param {import('discord.js').CommandInteraction} interaction - The interaction that triggered the command
   * @param {import('../services/websocket')} websocketService - The WebSocket service
   */
  async execute(interaction, websocketService) {
    throw new Error('Execute method must be implemented by subclasses');
  }

  /**
   * Get the command data for Discord API
   * @returns {Object} The command data
   */
  toJSON() {
    return {
      name: this.name,
      description: this.description,
      options: this.options
    };
  }
}

module.exports = BaseCommand; 