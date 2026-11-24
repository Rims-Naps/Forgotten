require('dotenv').config();
const { Client, GatewayIntentBits } = require('discord.js');
const logger = require('./utils/logger');
const WebSocketService = require('./services/websocket');
const CommandHandler = require('./commands/commandHandler');
const EventHandler = require('./events/eventHandler');

const requiredVariables = ['DISCORD_TOKEN', 'CLIENT_ID', 'WS_SECRET_KEY'];
const missingVariables = requiredVariables.filter((name) => !process.env[name]);
if (missingVariables.length > 0) {
  console.error(`Missing required environment variables: ${missingVariables.join(', ')}`);
  console.error('Copy .env.example to .env and supply your local values.');
  process.exit(1);
}

// Debug logging for environment variables
logger.info('Environment variables:');
logger.info(`DISCORD_TOKEN: ${process.env.DISCORD_TOKEN ? 'Token exists' : 'Token is missing'}`);
logger.info(`WS_PORT: ${process.env.WS_PORT}`);
logger.info(`WS_SECRET_KEY: ${process.env.WS_SECRET_KEY ? 'Secret key exists' : 'Secret key is missing'}`);

// Initialize Discord client
const client = new Client({
  intents: [
    GatewayIntentBits.Guilds,
    GatewayIntentBits.GuildMessages,
    GatewayIntentBits.MessageContent
  ]
});

// Initialize services
const websocketService = new WebSocketService(client);
const commandHandler = new CommandHandler(client, websocketService);
const eventHandler = new EventHandler(client, websocketService);

// Set up event handler
eventHandler.setCommandHandler(commandHandler);
eventHandler.initialize();

// Initialize WebSocket server
const wsPort = Number.parseInt(process.env.WS_PORT || '8080', 10);
if (!Number.isInteger(wsPort) || wsPort < 1 || wsPort > 65535) {
  logger.error('WS_PORT must be an integer from 1 through 65535');
  process.exit(1);
}
websocketService.initialize(wsPort);

// Deploy commands when the bot is ready
client.once('Ready', async () => {
  try {
    // Get the first guild the bot is in
    const guild = client.guilds.cache.first();
    if (guild) {
      await commandHandler.deployCommands(guild.id);
    } else {
      logger.error('No guilds found to deploy commands to');
    }
  } catch (error) {
    logger.error('Error deploying commands:', error);
  }
});

// Start the bot
client.login(process.env.DISCORD_TOKEN); 
