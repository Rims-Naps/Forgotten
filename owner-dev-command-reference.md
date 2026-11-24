# Forgotten RSPS — Owner / Developer Command Reference

> **Ranks covered:** `OWNER` and `DEVELOPER`
> These ranks have access to **all** commands in the game. This sheet covers only the commands exclusive to or most relevant for Owner/Developer use.

---

## 🗂️ Item & Economy Tools

| Command | Description |
|---------|-------------|
| `item <id> [amount]` | Spawn an item into your inventory |
| `itemall <startId> <endId>` | Spawn a range of item IDs |
| `spawn <name>` | Spawn an item by exact name |
| `giveall <id> <amount>` | Give an item to every online player |
| `wipeall <id> <amount>` | Partial-wipe an item from all players (leaves half) |
| `fullwipe <id>` | Fully remove an item from all players (inv, bank, equip) |
| `itemineco <id>` | Count total copies of an item across the economy |
| `cashineco` | Calculate total gold value in the economy |
| `takeitem <id> <amount> <player>` | Remove items from a specific player |
| `emptyitem <id>` | Delete all of a specific item from your own inventory |
| `ad <amount> <player>` | Add to a player's total donated amount |
| `editloot` | Open the loot table editor |
| `clrpos` | Clear the Player-Owned Shop purchase history |

---

## 🖥️ Server Control & Data

| Command | Description |
|---------|-------------|
| `reload` | Reload item defs, NPC drops, shops, store items |
| `reloadshops` | Reload shops only |
| `reloadall` / `reload22` | Full reload (shops, drops, items, AoE, interfaces, dialogues) |
| `reloadaoe` | Reload AoE system data |
| `reloadpunishments` | Reload IP bans and mutes |
| `reloadp` | Reload UUID, MAC, and IP punishment lists |
| `reloadnewbans` | Reload UUID & MAC bans |
| `reloadipbans` | Reload IP bans |
| `reg` | Reload region clipping and custom objects |
| `groupa` | Reload Group Ironman group data |
| `savegim` | Save all Group Ironman data |
| `save` | Save your own character |
| `saveall` | Save all online players |
| `update <ticks>` | Schedule a server update/shutdown countdown |
| `locklogins` | Toggle server login lock |
| `whitelist <ip>` | Add an IP to the connection whitelist |
| `worldnpcs` | Show total NPC count in the world |
| `checktasks` | Show number of currently running Tasks |
| `memory` | Show heap memory usage in MB |
| `uniqueips` / `uip` | Count unique IP addresses online |
| `loaddaily` | Reload daily voting/streak reward tables |

---

## 🎮 Player & Game Mode Management

| Command | Description |
|---------|-------------|
| `gm <mode> <player>` | Set a player's game mode (`1`=Normal, `2`=Ironman, `4`=Exiled) |
| `gamemode <1/2/4>` | Set your own game mode |
| `freeze <player>` | Freeze a player's movement for 15 ticks |
| `gambleban <player>` | Gamble-ban a player |
| `ungambleban <player>` | Remove a player's gamble ban |
| `giveislands <amount> <player>` | Construct islands for a player |
| `fakedono <amount> <player>` | Simulate a donation (campaigns, rank, islands) |
| `ad <amount> <player>` | Manually add to a player's donation total |
| `dealstest <donated> <itemId> <qty>` | Test donation deal claim logic |

---

## ⚡ Global Events

| Command | Description |
|---------|-------------|
| `expon` | Start Global Double Skill XP event |
| `voteon` | Start Global Double Vote Points event |
| `bogo` | Start Global BOGO event |
| `doublenecro` | Start Global Double KoL Tickets event |
| `2xraids` | Enable double Raid Keys event |
| `2xraidsoff` | Disable double Raid Keys event |
| `streameventon` | Enable the Stream Event zone |
| `streameventoff` | Disable the Stream Event zone |
| `frenzyon` | Enable the Frenzy event |
| `frenzyoff` | Disable the Frenzy event |
| `resetperks` | Reinitialize server perks |
| `donationdeal` | Broadcast a donation deal world message |
| `allcc` | Move all online players into the Hades clan chat |
| `x2vote <minutes>` | Broadcast an x2 Vote event alert |
| `ee` | Manually increment and save the global vote counter |

---

## 🧪 Stat & Skill Testing

| Command | Description |
|---------|-------------|
| `master` | Max all your skills |
| `reset` | Reset all your skills to level 1 |
| `thieving <level>` | Set your Thieving level |
| `pure` | Equip a pure PKing setup with preset stats |
| `gearup` | Equip a dev gear preset |
| `spec` | Fill special attack to 150% |
| `god` / `op` | Toggle god mode (maxed combat stats + HP) |
| `setpray <level>` | Set your current prayer points |
| `sethp` / `sethealth <level>` | Set your current HP |
| `maxxx` | Print your current melee max hit |
| `setcrit1` | Set your crit chance to 1 |
| `ancients` / `ancient` | Switch to the Ancient spellbook |
| `lunar` / `lunars` | Switch to the Lunar spellbook |
| `curses` | Switch to the Curses prayer book |

---

## 🛠️ Debugging & Interface Testing

| Command | Description |
|---------|-------------|
| `anim <id>` | Play an animation ID on yourself |
| `gfx <id>` | Play a graphic ID on yourself |
| `getanim` | Print your last animation ID |
| `getgfx` | Print your last graphic ID |
| `pnpc <id>` | Transform your appearance into an NPC |
| `chelm` | Toggle cosmetic helmet |
| `interface` / `int <id>` | Open an interface by ID |
| `walkableinterface <id>` | Send a walkable interface |
| `object <id>` | Place an object at your position |
| `door <id>` | Place a door object at your position |
| `config <id> <state>` | Send a config/varp packet |
| `frame <id> <text>` | Send a string to a specific frame ID |
| `sendstring <id> <text>` | Send a string to a frame |
| `sendteststring <id>` | Send "TEST STRING" to a frame |
| `sendinterfacemodel <interface> <item> <zoom>` | Send an interface model |
| `senditemoninterface <f> <item> <slot> <amt>` | Test item-on-interface packet |
| `getintitem` | Print the ID/amount of your interacting item |
| `clani` | Print clan chat rank requirement info |
| `index` | Print your player index |
| `sound` | Play sound ID 319 at your location |
| `loc <id>` | Spawn a global object at your position |
| `np <amount> <id>` | Spawn multiple attacking NPCs on yourself |
| `up` / `down` | Move yourself one Z-level up or down |
| `dispose` | Dispose of your player object (caution) |
| `dumpspawns` | Dump region NPC spawns to the server log |

---

## 📍 Navigation & Location

| Command | Description |
|---------|-------------|
| `tele <x> <y> [z]` | Teleport to exact coordinates |
| `region <regionId>` | Teleport to a region by ID |
| `mypos` / `coords` / `c` | Print your current coordinates |
| `location` | Print your location name and coordinates |
| `lavaslay` | Teleport to Lava Slayer area |
| `earthslay` | Teleport to Earth Slayer area |

---

## 🐉 NPC Spawning & Management

| Command | Description |
|---------|-------------|
| `npc <id>` | Spawn an NPC at your position |
| `np <amount> <id>` | Spawn multiple aggressive NPCs on yourself |
| `delete <id>` | Despawn all NPCs of a given ID from the world |
| `addn <id>` | Spawn + permanently save an NPC to `world_npcs.json` |
| `add <id>` | Respawn an NPC from world spawn data |
| `spawnvote` | Spawn the Vote Boss |
| `spawndonoboss` | Spawn the Dono Boss |
| `spawnbeast` | Spawn the Slayer Beast |
| `spawnemerald` | Spawn the Emerald Champion |
| `spawnskele` | Spawn the Skeletal Demon |
| `spawnbunny` | Spawn Bunny (holiday event) |
| `spawnspring` | Spawn Dionaea (spring event) |
| `spawncupid` | Spawn Cupid (holiday event) |
| `spawnchest` | Spawn a chest NPC |
| `fixcoe` | Remove all NPC ID 9814 from the world |
| `startrift` | Start the Void Rift Event |
| `killrift` | End the Void Rift Event |
| `startCorrupt` | Start the Corrupt Rift Event |
| `killcorrupt` | End the Corrupt Rift Event |
| `startfight` | Start an Everthorn boss fight (personal) |
| `balloons` | Trigger a balloon drop party |

---

## 🔍 Lookup Tools

| Command | Description |
|---------|-------------|
| `find <item name>` | Search for an item ID by name |
| `id <item name>` | Alternative item name → ID lookup |
| `findnpc <name>` | Search for an NPC ID by name |
| `host <player>` | Resolve a player's IP, MAC, and UUID |
| `scan <player>` | Scan login logs for shared IPs |
| `uniqueips` / `uip` | Count unique IP addresses online |
| `checkpin <player>` | View a player's security PIN |
| `check <player>` | View a player's bank + inventory live |
| `checkbank <player>` | View a player's bank |
| `checkinv <player>` | View a player's inventory |
| `checkequip` / `checkgear <player>` | Copy a player's equipment to yourself |

---

*Quick reference for Owner / Developer use — Forgotten RSPS*
