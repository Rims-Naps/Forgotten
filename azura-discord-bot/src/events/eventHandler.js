const { Events } = require('discord.js');
const logger = require('../utils/logger');
const channels = require('../config/channels.json');

class EventHandler {
  constructor(client, websocketService) {
    this.client = client;
    this.websocketService = websocketService;
  }

  initialize() {
    this.client.once(Events.ClientReady, () => this.handleReady());
    this.client.on(Events.MessageCreate, (message) => this.handleMessage(message));
    this.client.on(Events.InteractionCreate, (interaction) => this.handleInteraction(interaction));
  }

  handleReady() {
    logger.info(`Logged in as ${this.client.user.tag}`);
  }

  handleMessage(message) {
    if (message.author.bot) return;

    // Find the channel type based on the channel ID
    const channelEntry = Object.entries(channels).find(([_, id]) => id === message.channelId);
    
    if (channelEntry) {
      const [channelKey, _] = channelEntry;
      const messageType = channelKey;

      const gameMessage = {
        type: messageType,
        username: message.author.username,
        message: message.content
      };

      this.websocketService.broadcastToGame(gameMessage);
    }
  }

  handleInteraction(interaction) {
    if (!interaction.isCommand()) return;
    
    // Pass the interaction to the command handler
    this.commandHandler.handleCommand(interaction);
  }

  setCommandHandler(commandHandler) {
    this.commandHandler = commandHandler;
  }
}

module.exports = EventHandler; 