const logger = require('../utils/logger');
const PlayersCommand = require('./PlayersCommand');
const StatsCommand = require('./StatsCommand');
const AnnouncementCommand = require('./AnnouncementCommand');
const BackupCommand = require('./BackupCommand');
const CharFileCommand = require('./CharFileCommand');
const LogFileCommand = require('./LogFileCommand');
const KillCommand = require('./KillCommand');
const MoveHomeCommand = require('./MoveHomeCommand');
const SendItemCommand = require('./SendItemCommand');
const ListenCommand = require('./ListenCommand');
const BroadcastCommand = require('./BroadcastCommand');
const KickPlayerCommand = require('./KickPlayerCommand');
const PlayerInfoCommand = require('./PlayerInfoCommand');

class CommandFactory {
  constructor() {
    this.commands = new Map();
    this.registerCommands();
  }

  registerCommands() {
    // Register all available commands
    this.registerCommand('players', new PlayersCommand());
    this.registerCommand('stats', new StatsCommand());
    this.registerCommand('announce', new AnnouncementCommand());
    this.registerCommand('backup', new BackupCommand());
    this.registerCommand('charfile', new CharFileCommand());
    this.registerCommand('logfile', new LogFileCommand());
    this.registerCommand('kill', new KillCommand());
    this.registerCommand('movehome', new MoveHomeCommand());
    this.registerCommand('senditem', new SendItemCommand());
    this.registerCommand('listen', new ListenCommand());
    this.registerCommand('broadcast', new BroadcastCommand());
    this.registerCommand('kick', new KickPlayerCommand());
    this.registerCommand('playerinfo', new PlayerInfoCommand());
  }

  registerCommand(name, command) {
    this.commands.set(name, command);
    logger.debug(`Registered command: ${name}`);
  }

  getCommand(name) {
    return this.commands.get(name);
  }

  getAllCommands() {
    return Array.from(this.commands.values());
  }

  // Get all commands in the format expected by Discord.js
  getCommandsForDiscord() {
    return this.getAllCommands().map(command => command.toJSON());
  }
}

module.exports = CommandFactory; 