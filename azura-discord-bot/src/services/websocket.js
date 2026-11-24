const WebSocket = require('ws');
const logger = require('../utils/logger');
const { CHANNEL_TYPES } = require('../config/constants');
const channels = require('../config/channels.json');
const EventEmitter = require('events');
const { AttachmentBuilder } = require('discord.js');

class WebSocketService extends EventEmitter {
  constructor(client) {
    super();
    this.client = client;
    this.gameClients = new Set();
    this.wss = null;
  }

  initialize(port) {
	this.wss = new WebSocket.Server({ host: '127.0.0.1', port });
    
    this.wss.on('connection', (ws, req) => this.handleConnection(ws, req));
    
	logger.info(`WebSocket server started on 127.0.0.1:${port}`);
  }

  handleConnection(ws, req) {
    const ip = req.socket.remoteAddress;
    logger.info(`New WebSocket connection from ${ip}`);

    // Verify secret key
    const url = new URL(req.url, 'ws://localhost');
    const secretKey = url.searchParams.get('key');
    
    if (secretKey !== process.env.WS_SECRET_KEY) {
      logger.warn(`Invalid secret key from ${ip}`);
      ws.close();
      return;
    }

    this.gameClients.add(ws);
    logger.info(`Game client connected from ${ip}`);

    ws.on('message', (message) => this.handleMessage(message));
    ws.on('close', () => this.handleClose(ws, ip));
  }

  handleMessage(message) {
    try {
      const data = JSON.parse(message);
      
      // Emit the message event for command handlers
      this.emit('message', data);
      
      // If it's a command response, don't try to send it to a channel
      if (data.type && data.type.endsWith('_response')) {
        return;
      }
      
      let targetChannel;

      // Handle file messages
      if (data.type === 'file') {
        this.handleFileMessage(data);
        return;
      }

      // Find the channel ID based on the message type
      const channelEntry = Object.entries(channels).find(([key, _]) => 
        CHANNEL_TYPES[key] === data.type
      );

      if (channelEntry) {
        const [channelKey, channelId] = channelEntry;
        logger.debug(`Found channel entry: ${channelKey} with ID: ${channelId}`);
        targetChannel = this.client.channels.cache.get(channelId);
        
        if (targetChannel) {
          // Format message based on channel type
          let formattedMessage = this.formatMessage(data, channelKey);
          targetChannel.send(formattedMessage);
        } else {
          logger.warn(`Target channel not found for type: ${data.type}`);
        }
      } else if (data.type === 'charfile') {
        // Handle charfile command specifically
        const commandData = {
          type: 'command',
          command: 'charfile',
          channel: data.channel,
          options: {
            player: data.username
          }
        };
        
        // Send the formatted command data
        for (const client of this.gameClients) {
          if (client.readyState === WebSocket.OPEN) {
            client.send(JSON.stringify(commandData));
          }
        }
          } else if (data.type === 'message') {
            const targetChannel = this.client.channels.cache.get(data.channel);
            if (targetChannel) {
              targetChannel.send(data.message);
            } else {
              logger.warn(`Target channel not found: ${data.channel}`);
            }
          } else {
            logger.warn(`Unknown message type: ${data.type}`);
          }
    } catch (error) {
      logger.error('Error processing game message:', error);
    }
  }

  async handleFileMessage(data) {
    try {
      const { channel, filename, content } = data;
      
      if (!channel || !filename || !content) {
        logger.warn('Missing required file data');
        return;
      }

      const targetChannel = this.client.channels.cache.get(channel);
      if (!targetChannel) {
        logger.warn(`Target channel not found for file: ${filename}`);
        return;
      }

      // Convert base64 to buffer
      const buffer = Buffer.from(content, 'base64');
      
      // Create attachment
      const attachment = new AttachmentBuilder(buffer, { name: filename });
      
      // Send file to channel
      await targetChannel.send({ files: [attachment] });
      logger.info(`File ${filename} sent to channel ${channel}`);
    } catch (error) {
      logger.error('Error handling file message:', error);
    }
  }

  formatMessage(data, channelKey) {
    let formattedMessage = `**${data.username}**: ${data.message}`;
    
    // Add special formatting for certain channels
    switch (channelKey) {
      case 'drops':
        formattedMessage = `🎉 **${data.username}** received: ${data.message}`;
        break;
      case 'logins':
        formattedMessage = `👤 **${data.username}** ${data.message}`;
        break;
      case 'punishments':
        formattedMessage = `⚠️ **${data.username}** ${data.message}`;
        break;
      case 'store':
        formattedMessage = `🛍️ **${data.username}** ${data.message}`;
        break;
      case 'daily_deals':
        formattedMessage = `💰 **${data.username}** ${data.message}`;
        break;
      case 'active_events':
        formattedMessage = `🎮 **${data.username}** ${data.message}`;
        break;
    }
    
    return formattedMessage;
  }

  handleClose(ws, ip) {
    this.gameClients.delete(ws);
    logger.info(`Game client disconnected from ${ip}`);
  }

  sendMessage(message) {
    if (this.gameClients.size === 0) {
      logger.warn('No game clients connected to send message to');
      return false;
    }

    try {
      const messageStr = JSON.stringify(message);
      for (const client of this.gameClients) {
        if (client.readyState === WebSocket.OPEN) {
          client.send(messageStr);
        }
      }
      return true;
    } catch (error) {
      logger.error('Error sending message to game:', error);
      return false;
    }
  }

  broadcastToGame(message) {
    return this.sendMessage(message);
  }
}

module.exports = WebSocketService; 
