# Forgotten

Forgotten contains a Java game server, a standalone client, a RuneLite client, and an optional Discord bot.

## Windows local development

1. Install Maven and configure Zulu JDK 8 and 11 in Maven's `toolchains.xml`. The server and standalone client build with JDK 8. RuneLite builds and runs with JDK 11. The Windows launchers use the Zulu installation paths shown in the scripts.
2. Download [cache-v1.1.zip from Dropbox](https://www.dropbox.com/scl/fi/i06z5f8q84jtq5lbieubd/cache-v1.1.zip?rlkey=rpgywss7jao217uxpkh0jiock&st=sc4oo8vp&dl=0). Keep it zipped and place it in XAMPP's `htdocs` directory, typically `C:\xampp\htdocs`.
3. Start Apache in XAMPP. Verify that `http://localhost/cache-v1.1.zip` serves the archive before launching the client.
4. Run `build.bat` from the repository root to build and copy the three application JARs.
5. Run `startup.bat`. The game server listens on port 43594 and the launcher then opens RuneLite. Players automatically join Help on login.

If Apache uses another port, launch the client JVM with `-Dazura.cacheUrl=http://localhost:PORT/cache-v1.1.zip`. If you get a 404, check the Apache document root and the archive's exact filename. If the game port is occupied, close the existing server before relaunching.

At startup, the server creates an empty current-month donation reward schedule if one is missing. Configure rewards explicitly before offering a campaign.

## Optional Discord integration

Install Node.js and run `npm ci` in `azura-discord-bot`. Copy `.env.example` to `.env`, supply your Discord application credentials and shared WebSocket secret, and configure your own channels before setting `DISABLE_DISCORD=false` in `startup.bat`. Keep real credentials and player data outside version control.

## Production

XAMPP and the localhost cache URL are development defaults. Production deployments should configure an HTTPS cache endpoint via `AZURA_CACHE_URL` or `-Dazura.cacheUrl=...`, provision their own runtime data, and use their own credentials and Discord configuration.
